# Playtest W7: missions, the tutorial and the mission editor

You need **a second person for about 20 minutes**: a beginner, for part 2. The rest you do alone. The core takes about an hour and a half and is all the gate needs from you. Everything, with the campaign tool, the other six missions and the extras, takes about two and three quarter hours.

**All of it is optional.** The build goes on either way (`docs/adr/0037`). Anything you do not answer stays unconfirmed until you do. Answer in the chat whenever you like, for example "1: yes, 11 min, 2: yes, 3: yes with the recipe". Or write in `docs/waves/W7/spelprov-anteckningar.md`. A form to copy is in section 14, and the signature line is in section 15.

**Which build this was checked against.** Every key press, row, word on screen and mission fact below was checked on 2026-12-04 against commit `0559eb2`, the tip of branch `w7` (first written 2026-12-03 for `b99de43`). **You will play after W9, and W8 and W9 will change the build before then:** W8 plans missions for 2–4 players and more ship classes in the setup; W9 plans music, more sound and the look. So before you play, ask the builder to check this protocol against the build you will play, to say what W8 and W9 changed in missions, and to write that build's commit in your answers (P17).

| Part | Time | Who | |
|---|---|---|---|
| 1 Start | 3 min | you | |
| 2 **The core:** a beginner flies the tutorial, Övningen | 20 min | a beginner; you watch | **decides the gate** |
| 3 **The core:** the first mission, Slungan, as a player meets it | 10 min | you | informs |
| 4 **The core:** the tester's progress file, then Budet, Krökta skott and Tjuven | 24 min | you | informs |
| 5 **The core:** build a mission in the editor | 25 min | you | **decides the gate** |
| 6 The campaign tool | 10 min | you | optional |
| 7 The other six missions | about 7 min each | you | optional |
| 8 Extras | 25 min | you | optional |
| 9 Questions | 5 min | | |

**The core (87 min):** parts 1–5 and 9. Parts 4 and 5 can change places. If time is short, do part 5 first: it decides.

**Short version (50 min).** Do parts 1, 2 and 5, then answer questions 1–3. That answers the plan's check.

**Why these three missions in part 4.** The campaign is no longer one chain. After Övningen, Slungan, Snålskjuts and Budet it has two branches: Bogseringen → Kometen → Bärgning → Samlaren (the tether), and Rivningen → Krökta skott → Tjuven (the weapons). A progress file for a tester now opens every mission (part 4 A), so any mission can be flown from the menu, with its briefing, results, stars and recording.
- **Budet** is the mission both branches hang on, and the first with the tether. Nobody sees the rest of the campaign without winning it.
- **Krökta skott and Tjuven** end the weapons branch. In round 1 the mission critic judged that Krökta skott asks the finest aim of the ten and that Tjuven is the mission fewest players will finish (`docs/waves/W7/banor.md`, N2 and N3). Both are won by a script that works its aim out. Whether a person can is the thing most in need of you.
- **Kometen,** which the earlier protocol had you fly as a test play from the editor, is now in part 7. The critic found it fair and the best built of the ten.
- Each mission of part 4 has a fixed time. **Stop when it is up, won or not.** "Not won in eight minutes" is an answer.

This protocol does not depend on those of W4, W5 and W6.

## Decided in advance

- **Questions 1, 2 and 3 decide the check, and nothing else does.** They are the plan's human check for W7 (`docs/genomforandeplan.md`, "W7 Uppdrag och övning"), word for word: *"En nybörjare klarar övningsuppdraget utan hjälp. Bygg ett eget uppdrag med tre mål och två händelser."*
- **The check is passed if all four of these hold:**
  1. **A beginner flew.** Someone who, before sitting down, has not flown Fysix 2 or its flight lab, has not watched it being flown, and has not read this protocol or the missions' texts. Not you: you have flown since W1. Not the builder. They must read Swedish, since the tutorial's texts are Swedish only.
  2. **They completed it.** The results screen says `Övningen: uppdraget klart`.
  3. **Without help.** Nothing was said or shown to them beyond what "What the beginner may be told" in part 2 allows, and they got there within 20 minutes of the briefing first appearing.
  4. **You built a mission.** It has at least three goals and two events. It was saved (`Sparad som … med uppdraget …`), opened again, and test played with at least one event in the panel's list. You may follow the recipe in part 5: the plan does not say "without help" for this half.
- **Why 20 minutes.** The plan sets no time. The tutorial cannot be lost (99 lives, no clock), so without a limit "completed" would always be yes in the end. The builder's scripted run takes 72 s, and the tutorial's two-star limit is 300 s. Twenty minutes is four times that limit. If you want another limit, say so before the beginner starts. A limit changed afterwards does not count.
- **A tutorial started again counts from the first briefing.** The pause menu of a mission now has a row `Börja om uppdraget`, which starts the tutorial again from step 1. If the beginner chooses it, the 20 minutes still run from the first briefing. Note that it happened (P18).
- **No beginner at hand:** fly the tutorial yourself, so that you can answer the checks T1–T3 and see the lock open in part 3. Question 1 then stays unanswered, and the check is not passed yet.
- **What a "no" means:**
  - **The beginner got stuck or was helped:** the step where it happened becomes a fix: a text, a distance, a limit, or a key shown on screen. A new beginner then flies it on a later build. The first one has seen it and no longer counts.
  - **The beginner needed more than 20 minutes:** the slowest steps become fixes in the same way.
  - **You could not finish the mission in part 5:** each place you got stuck becomes a fix in the editor. You try again on a later build.
- **The rest does not decide the check.** Questions 4–7, the checks T1–T32 and the 94 decisions in section 10 become fixes, values to try or proposed changes to requirements.
  - Seven decisions bear on requirements that are still in progress: 67.1, 67.2, 68.1, 73.1, 73.2, 73.4 and 73.11 (section 11). 76.10 and 78.2 ask the same as 73.4.
  - Some would change a file format that W7's gate freezes. They are marked **F** in section 10.
  - A mission of part 4 or 7 that you do not win decides nothing. It tells the builder where a person stops.
- **No answer stops the build.** The W7 gate is passed only when you have answered questions 1–3 and signed section 15.

## What to note while you play

- **In part 2:** the clock time when each `Steg n av 6` appears, each ship lost, each place the beginner hesitated, and what they said. A table to fill in is in part 2.
- **For each mission:** how many tries, whether you won, the results' line `Stjärnor …   tid … s, bränsle …, skada …`, and what was hardest.
- **In part 5:** each place you had to look at the recipe twice, and each place the editor did something other than the recipe says.
- **Anything that froze, stuttered, was cut off or looked wrong:** where, and what you had just done.

The log goes to `flygningar/spelprov-w7.log`. Every try of a mission started from the menu is saved in `flygningar/` as a recording named `uppdrag-….replay`, also a try you leave from the pause menu. Test plays from the editor are not saved.

**The screen text is in Swedish.** Below, what you see on screen is written `like this`. Distances are in the game's unit e, speeds in e/s. A fighter is 12 e long. Numbers with decimals are written with a dot on screen (`bränsle 3.5`).

| On screen | Means |
|---|---|
| `Spela`, `Flyglabb`, `Editor`, `Inställningar`, `Profiler`, `Avsluta` | the main menu's six rows: Play, Flight lab, Editor, Settings, Profiles, Quit |
| `Läge`: `Duell`, `Lopp`, `Lopp, först i mål`, `Vågor`, `Uppdrag` | mode: duel, race, race first to the finish, Waves, mission |
| `Uppdrag`, `Regler`, `Svårighetsgrad` (`lätt`, `medel`, `svår`), `Starta` | the mission's row, rules, level of difficulty (easy, medium, hard), start |
| `Regler   Modern`, dimmed | the rule set a mission is flown under. It cannot be changed in the mode `Uppdrag` |
| `Slungan (låst)`; `Starta`: `låst` | the mission is locked, and cannot be started |
| `Kampanjen Stjärnvägen`; `2. Slungan  låst: vinn först Övningen` | the campaign's list, to the right of the rows; locked: first win Övningen |
| `Slungan  **·`; `*` and `·` | the best stars a win has earned: a star earned, a star not earned |
| `Stjärnornas gränser (högst):`; `**·  tid 120 s, skada 60` | the star limits of the chosen mission, under the campaign's list: at most this time and damage for two stars |
| `(2 rader till får inte plats)`; `(3 till ovanför)` | lines left out for lack of room, counted: of a text; of the campaign's list |
| `Genomgång: Slungan`, `Starta uppdraget` | the briefing's screen, and its one row: start the mission |
| `Liv 3   Tid kvar 125 s`; `Liv 99` | lives and the time left; lives, in a mission without a clock |
| `> …` | the mission's latest text, typed out |
| `[ ] …`; `( ) … (valfritt)`; `[x] …: klart`; `[!] …: misslyckades` | a required goal; an optional goal; a goal reached; a goal failed |
| `… (2/6)` | how far a counted goal has come |
| `Slunga! +100`, `Nära passage`, `Fullt varv`, `Krökt skott`, `Landning på rörlig kropp`; `Flygkonst 300 p` | a stunt just flown: a sling, a near pass, a full lap, a curved shot, a landing on a moving body; the sum of aerobatics points |
| `Slungan: uppdraget klart`; `Slungan: uppdraget misslyckades` | the results: won; lost |
| `Stjärnor **·   tid 63 s, bränsle 0, skada 30` | stars, and the time, fuel and damage they were judged by, each rounded up |
| `För *** krävs högst: tid 61 s, skada 10` | what the next star asks |
| `Försök igen`, `Till menyn` | the results' rows after a lost mission: try again, to the menu |
| `Nästa uppdrag   Snålskjuts`, `Flyg igen`, `Till menyn` | the rows after a won mission: on to the mission it opened, fly this one again, to the menu |
| `Paus`: `Fortsätt`, `Börja om uppdraget`, `Avbryt matchen` | pause in a mission: continue, start the mission again, leave it |
| `Broms   Bomber 0`; `Efterbrännare   Bomber 3` | the ship's equipment on the display, brake or afterburner, and its bombs |

## 1. Start (3 min)

1. Make sure the screen is awake and the sound is on.
2. In the folder `fysix2`, run:

   ```
   mkdir -p flygningar && ./gradlew run 2>&1 | tee -a flygningar/spelprov-w7.log
   ```

   The `-a` matters: you start the game twice (part 4 A), and without it the second start would wipe the first log.
3. The window opens at 1280 × 720. It can be made larger, and no smaller than 1024 × 640 (decision 70.10).
4. In the menus, Up and Down choose a row, Enter picks it, and Esc goes back. Left and Right change a row's value. Up from the top row goes to the bottom row. Rows that cannot be chosen are dimmed and skipped.
5. A mission is flown by the first seat that plays, `Spelare 1`, with player 1's keys. **Check that the row `Spelare 1` in the setup says `människa`.** Wins and stars are kept per profile, and for the player without one; the tester's file of part 4 opens the missions only for the player without a profile.
6. **The game's own folder is `.fysix2` in your home folder:** `~/.fysix2/`, on a Mac `/Users/<you>/.fysix2/` (hidden in Finder). Your progress is the file `framsteg.json` there. If you have won missions before, the campaign in part 3 will not look as a new player meets it; to see that, move the file aside first, with the game closed: `mv ~/.fysix2/framsteg.json ~/.fysix2/framsteg-fore-provet.json`. Part 4 A says how to put it back.

| Player 1 | Key | In the settings (`Inställningar`, `Styrning, spelare 1`) |
|---|---|---|
| Turn | Left and Right arrows | `Sväng vänster`, `Sväng höger` |
| Thrust | Up arrow | `Gas` |
| Turn the nose backward, against your motion | Down arrow | `Vänd mot färden` |
| Fire the cannon | full stop | `Skjut` |
| Brake or afterburner, whichever the mission gives the ship | comma | `Förmåga` |
| Drop a bomb (only Rivningen has bombs) | `-`; on a Swedish keyboard this may be the key marked `+`, right of 0 (P20) | `Andra vapnet` |
| **Tether:** hook the nearest cargo; press again to let go | Enter | `Vajer` |
| **Map:** shown while held | N | `Karta` |
| Zoom all the way out while held | M | `Zooma ut helt` |
| Pause | Esc | |

If your settings file or profile is older than W7, the game gives it the shipped keys for `Vajer` and `Karta` where they are free. If Enter or N does nothing, look there first.

## 2. The core: a beginner flies Övningen (20 min)

**This part decides** the first half of the plan's check: questions 1 and 2.

**Setting up, before the beginner sits down.**
1. In the main menu, `Spela` is the top row: press Enter.
2. At `Läge`, press Left once (from `Duell`), or Left or Right until it says `Uppdrag`. The screen's title becomes `Uppdrag`, and the second row, `Uppdrag`, says `Övningen`. To the right of the rows stand the campaign and the tutorial's star limits; under the rows stands its briefing.
3. `Regler` says `Modern`, dimmed: a mission is always flown under it. Leave `Svårighetsgrad` at `medel`.
4. Press Up once. The cursor goes to `Starta`, the last row. Do not press Enter.

**What the beginner may be told.** Say this, and nothing more:

> *"Det här är ett flygspel. Följ det som står på skärmen. Enter går vidare. Jag svarar inte på frågor medan du spelar, men säg gärna högt vad du tänker."*

- **Allowed:** that sentence; "what does the screen say?" as the answer to any question; starting the clock.
- **Not allowed:** naming or pointing at a key; saying what a step means or where something is; taking the keyboard; nodding or wincing at a try. If any of this happens, note the step. The check is then not passed "without help".
- **You may stop it** after 20 minutes: Esc, **Down twice**, Enter (`Avbryt matchen`). Mind the middle row: Esc, Down once, Enter is `Börja om uppdraget`, which starts the tutorial again from step 1 without asking.
- **Take the keyboard when the results appear.** After a win the first row is `Nästa uppdrag   Slungan`. An Enter there shows Slungan's briefing, and a second Enter starts Slungan (P19).

**What happens.** I read this in the mission's files and the code; I have not seen it.
- Enter on `Starta` shows the briefing, `Genomgång: Övningen`, typed out with a click for each character. It takes about eleven seconds. It says that the steps name player 1's keys as they are unless changed, and names them: the arrows, the Down arrow (`nedåtpil vänder nosen bakåt, mot färden`), full stop to fire and comma to brake. It also names N for the map and the faint line from the ship that shows where it is going, and says that the weapons work only in the hall in the west. **Enter starts the mission at once, typed out or not** (decision 70.7). Note whether the beginner read it to the end.
- The ship starts at rest with its nose up, in a hall without gravity. It has 99 lives, fuel that never runs out, the brake as its equipment and no bombs (`Broms   Bomber 0` on the display).
- **The cannon fires only in the hall,** where steps 1–4 are. From the planet of step 5 eastward no weapon fires (decisions 77.1 and 77.2).
- The display shows one step at a time: the line `> Steg n av 6, …` and the step's goal, `[ ] …`. The goals of the steps done stay listed above it, as `[x] …: klart`. When a step is done, the next text is typed and a checkpoint is saved. **Steps 1–3 name their keys in the text.**
- A ship that is lost comes back at the checkpoint of its step, and the display says `> Ingen fara. Du börjar om vid det steg du var på.`
- The results say `Övningen: uppdraget klart`, then a summary, the table, and `Stjärnor …   tid … s, bränsle 0, skada …`. Three stars ask for 120 s and at most 30 damage; two for 300 s and at most 100. With fewer than three stars a line under it says what the next star asks, such as `För *** krävs högst: tid 120 s, skada 30`.

**The six steps, and what to note at each.**

| Step | On the display | What it takes | Note |
|---|---|---|---|
| 1 Vrid | `Steg 1 av 6, vrid: vänsterpil och högerpil vrider nosen. Peka på måltavlan till vänster och skjut den med punkt.` | A target lies 500 e to the left. The cannon hits it only with the nose turned at it. **The step is a target to shoot, because a mission cannot see which way the ship points** (decision 73.2). | Did they find Left and the full stop from the text? Did they fly off instead of turning? **Did they see the target as a thing to shoot?** The target and the goal's ring round it are the same size (image review, N12). |
| 2 Gasa | `Steg 2 av 6, gasa: vrid nosen mot ringen åt andra hållet och gasa in i den med uppåtpil.` | A square zone to the right, about 700 e from the start. | Did they overshoot? Did they notice that the ship keeps going? |
| 3 Bromsa | `Steg 3 av 6, bromsa: stanna i nästa ruta. Håll komma för bromsen, eller vänd nosen bakåt med nedåtpil och gasa.` | Be inside the next square, 500 e wide, at 10 e/s or less. **It can be made without the brake**, by turning round and burning, and the text says so (decision 73.11). The mission critic reckoned that from more than about 400 e/s the brake cannot stop the ship inside the square. | **Which way did they stop:** comma, turning round by hand, or the Down arrow and thrust? How many times did they fly through the square too fast? Did the briefing's words for the Down arrow read right (P1)? |
| 4 Sväva | `Steg 4 av 6, sväva: över plattan snett nedåt drar tyngden. Håll dig i rutan där i fyra sekunder med korta gaspådrag.` | A square over a pad, down and to the right, where a field pulls down. Four seconds inside it, in all. | Did they find the square? Did they crash on the floor? Did short bursts come by themselves? |
| 5 Bana | `Steg 5 av 6, bana: flyg ett varv runt Klotet utan att landa. Håll farten under 100 och styr runt med korta gaspådrag.` | One lap round the planet Klotet, inside its pull, without landing. Leaving the pull, landing or being lost starts the lap over (`0073`). The display should also say `Fullt varv! +200`. **The hint is new:** the mission critic found that the old one did not work, and that this is the step where a beginner stops (B6). | How many tries? Did they land or crash on Klotet? **Did they follow the hint: under 100, short bursts?** `Fart` on the display shows the speed. |
| 6 Slunga | `Steg 6 av 6, slunga: porten kräver mer fart än motorn ger. Flyg österut tätt förbi Järnklotet med full gas och genom porten.` | Pass the gate at the far right, eastward, at 500 e/s or more. The engine alone gives 450 in open space. The critic measured that a pass 800 e or more from Järnklotet misses or comes too slow. | How many tries? Did they hit Järnklotet? Did they see why a try was too slow, and that they must fly back for a new one? Did they try to fire here, where the weapons are locked? |

Fill in as you watch:

```
Beginner: (who; flown anything like it before?)        Briefing read to the end: (yes / no)
Step   Began (clock)   Ships lost   Hesitated or stuck at   Said
1 Vrid          saw the target as a thing to shoot: (yes / no)
2 Gasa
3 Bromsa        stopped with: (comma / turned round / Down arrow / other)
4 Sväva
5 Bana          followed the hint: (yes / no)
6 Slunga
Results at (clock):        Stars:        tid … s, skada …
Opened the pause: (no / yes: chose …)
Help given: (none / at step …: what)
```

When the results stand: choose `Till menyn` (Down twice, Enter).

**Answer questions 1 and 2 now, and T1–T3 and T28, before you read on.**

*Decisions met here:* 67.2, 70.7, 73.2, 73.3, 73.8, 73.9, 73.11, 77.1, 77.2, 78.3, 78.4.

## 3. The core: the first mission, Slungan, as a player meets it (10 min)

**This part decides nothing.** It informs questions 4 and 6, T4–T9, T22, T23, T29, and the decisions listed at its end. Slungan is the campaign's second mission and opens when Övningen is won. Do this part before part 4 A: the tester's file takes the locks away.

**The campaign, the lock and the star limits.**
1. In the main menu choose `Spela`. The setup still says `Uppdrag`. Go Down once to the row `Uppdrag`.
2. **To the right of the rows** stands the campaign: `Kampanjen Stjärnvägen`, its description, and eleven lines. The chosen one has a `>`.
   - Övningen should show the stars the beginner earned, as `*` and `·`. `2. Slungan  ···` is open.
   - The nine after it say `låst: vinn först …`, each naming the mission that opens it. `5. Bogseringen  låst: vinn först Budet` and `9. Rivningen  låst: vinn först Budet` are where the two branches begin.
   - Under the list: `Stjärnornas gränser (högst):` and a line for each star of the chosen mission that has a limit.
   - **Under the rows** stands the chosen mission's briefing.
3. Press Right once: `Slungan`. Its limits should read `**·  tid 120 s, skada 60` and `***  tid 61 s, skada 10`.
4. Press Right once more: `Snålskjuts (låst)`. The last row now says `Starta` … `låst`, and the cursor cannot go there. A locked mission's limits and briefing are shown all the same.
5. **Go through all eleven** with Right, ten presses in all from `Övningen`; one more comes round to `Övningen`. Each time: is the campaign's list readable to its end, is the chosen one marked, and does anything lie on the key help at the bottom or run out of the window (image review, H1)? Then go to `Slungan`.
6. Go Down three times (`Svårighetsgrad`, `Spelare 1`, `Starta`; `Regler` is passed by) and press Enter.

**The briefing and the board.** `Genomgång: Slungan` is typed out at 40 characters a second, with a click for each character but a space. It takes about 14 seconds. Let it finish once and listen. Is the whole text there, and does it wrap well? Then press Enter.

**The mission.** From its files:
- **The briefing says:** the speed gate lets through only what comes faster than the engine can go in open space. But near a heavy body, in its pull, the engine gives more. The moon Månen circles Fyrklotet and passes the gate once a lap. Wait for it, fly close behind it at full thrust and go on through the gate. The map is shown with N: there you see where the moon is. Keep off the moon's surface: it pulls harder than the engine, and only the afterburner lifts you from there. The afterburner is on the comma key here, where the tutorial had the brake. The fuel does not run out here.
- **Winning:** through the gate at 540 e/s or more (`[ ] Genom fartporten i minst 540`). Optional: a sling past the moon (`( ) Slunga dig förbi Månen (valfritt)`).
- **Clock and lives:** 125 s, three lives. The display shows `Efterbrännare   Bomber 0`: the ship has no bombs (decision 77.2).
- **The moon** goes round in 70 s. By `0077` it first passes the gate about 45 s in and again about 115 s in. So a try has two chances, and begins with a wait. How does the wait feel, and is 125 s enough (decision 77.10)?
- **Stars:** one for winning; two within 120 s and 60 damage; three within 61 s and 10 damage, which needs the first pass.
- **The scripted run: 45.8 s, no damage. That is a machine's time:** it knows where the moon will be and never misses.
- A ship that comes to rest on the moon lifts on the afterburner, pressed anew for each burst (`0077`). Try it only if it happens.

**While you fly, try these.**
1. **The map.** Hold N. The whole level should fill the pane: the field's edge as a frame, the bodies where they are now, the moon's orbit as a circle, the gate ringed as a goal, and your ship as a ringed dot in your colour. The radar is gone while it shows. Let go, and the world comes back. Did you find yourself and the moon at a glance?
2. **Aerobatics.** A pass round the moon should show `Slunga! +100` for two and a half seconds, and `Nära passage! +50` if you came very close. The sum stands as `Flygkonst … p`.
3. **The typed line.** Each new `> …` text is typed from its first character, with the same click.
4. **The tank.** Hold the comma key for a while. The afterburner burns a fifth of a tank a second elsewhere; here the tank should never empty. Note what `Bränsle` shows (telemetry, question 1; decision 77.8).
5. **The pause.** Press Esc: `Fortsätt`, `Börja om uppdraget`, `Avbryt matchen`. Choose `Börja om uppdraget` once. The mission should start again at once, without the briefing, with the clock at 125 and three lives (decision 78.3).
6. **A lost try.** If you lose, the results offer `Försök igen`, which flies the mission again without the briefing, and `Till menyn`.

**After it.**
1. The results type the summary first, then the table, the stars' line, the next star's line (`För *** krävs högst: tid 61 s, skada 10`, unless you earned all three), each goal, and a line `Flygkonst: spelare 1 … p` if you flew a stunt. The results ignore keys for their first second and a half.
   - The time in the stars' line is rounded **up**: a run of 61.02 s shows `tid 62 s`, beside a third star not earned (decision 78.6).
   - After a win the rows are `Nästa uppdrag   Snålskjuts`, `Flyg igen`, `Till menyn`. Choose `Till menyn`.
2. Choose `Spela` again and look at the campaign. Slungan should now show its stars, in the list and in the row `Uppdrag`, and Snålskjuts should be open.
3. **The recordings.** In a terminal, in the folder `fysix2`:

   ```
   ls flygningar/ && grep -h '^setup mission' flygningar/uppdrag-*.replay
   ```

   There should be a file `uppdrag-….replay` and a line for each try, the one you left with `Börja om uppdraget` too. A line reads such as `setup mission missions/slungan.json data/rules/modern.json medium …`. The log says `Uppdraget sparat i …` for each.
   - **You cannot watch a recording:** the game has no screen that plays one back (P3). The builder's tests play recordings back and compare the end.
   - **A recording plays back only in the build that made it.** Keep the files, and write the commit you played in your answers.
4. **Your progress file.** `~/.fysix2/framsteg.json` should name the missions won and their stars.

*Decisions met here:* 70.1, 70.2, 70.3, 70.6, 70.7, 70.8, 70.9, 70.11, 73.4, 73.6, 73.7, 73.8, 73.10, 77.2, 77.8, 77.10, 77.11, 78.2–78.7.

## 4. The core: the tester's progress file, then Budet, Krökta skott and Tjuven (24 min)

**This part decides nothing.** It informs questions 5 and 6, T10, T11, T23, T24, T26, T27, T29, T31, T32, and the decisions at the end of each mission.

### A. Open every mission (2 min)

The file `tools/playtest/framsteg-alla-oppna.json` holds one win, with one star, of each of the eleven missions, for the player without a profile. Copied into the game's folder as `framsteg.json`, it opens every mission. It is no part of the game; a test holds it to the campaign and shows that every mission then starts.

**Copying it replaces your own progress,** the beginner's stars among it. So save yours first.

1. Leave the game: `Avsluta` in the main menu. The game reads the file when it starts.
2. In a terminal, in the folder `fysix2`:

   ```
   mkdir -p ~/.fysix2
   [ -f ~/.fysix2/framsteg.json ] && cp ~/.fysix2/framsteg.json ~/.fysix2/framsteg-provet.json
   cp tools/playtest/framsteg-alla-oppna.json ~/.fysix2/framsteg.json
   ```

3. Start the game again with the command of part 1.
4. `Spela`; at `Läge` press Left once: `Uppdrag`. Every line of the campaign should now show `*··`, and none `låst`. If they are locked, `Spelare 1` has a profile: set it to `människa`.
5. **When you have played,** with the game closed, put back the progress you want:
   - what you and the beginner won in parts 2 and 3: `mv ~/.fysix2/framsteg-provet.json ~/.fysix2/framsteg.json`;
   - or, if you moved a file aside in part 1, what you had before the playtest: `mv ~/.fysix2/framsteg-fore-provet.json ~/.fysix2/framsteg.json`;
   - or nothing won at all: `rm ~/.fysix2/framsteg.json`.

   Stars you earn while the tester's file is in place are written to it, and go with it.

For each mission below: at the row `Uppdrag` press Right from `Övningen` as many times as said, then Down three times and Enter. Read the briefing, then Enter. **`Börja om uppdraget` in the pause (Esc, Down, Enter) is the quick way to a new try.**

### B. Budet (6 min): Right three times

From its files:
- **The briefing says:** a fragile box shall go from the quay here to the reception on the other side of Stenklotet. Fly close to the box and hook it with the tether. It weighs, and it swings: thrust and brake gently, and keep your distance to the planet. North and south of it lie radiation belts that destroy a ship: the way goes between them, past Stenklotet. Let go of the box with the tether's key when it hangs over the reception. The tether is Enter and the brake comma.
- **Winning:** the box left at the reception with at most 60 damage (`[ ] Lämna lådan vid mottagningen`). Optional: with at most 5 (`( ) Lämna lådan utan en skråma (valfritt)`).
- **Clock, lives, equipment:** 130 s, three lives, the brake.
- **Stars:** two within 100 s and 60 damage; three within 55 s, 9 fuel and 10 damage.
- **The scripted run: 40.5 s, fuel 6.5, no damage. A machine's time.**

**What to look for.**
- **The cargo.** The box is drawn as a sand-coloured crate with a band and a ring on top. Can you tell it from a container at play zoom?
- **The tether.** Enter hooks the nearest cargo within 80 e that is in sight. The tether is a line from the ship that sags while slack and is straight while it pulls: white, yellow from half its breaking pull, red near the break. Enter again lets go. A hard yank breaks it. Nothing tells you that it broke but the line going away (decision 75.6).
- **The belts.** They are new: they close the way round the planet outside its pull. A ship in one should read `> Strålbältet bränner skrovet! Vänd om: …` and is soon lost. How are they drawn, and did you see them before you were in one (decision 77.13)?
- **A box that is lost** stands on the quay again: `> Lådan gick förlorad och står åter på lastkajen.` With more than 60 damage the mission is lost.
- **After a win** the results should have two rows `Nästa uppdrag`: `Bogseringen` and `Rivningen`, then `Flyg igen` and `Till menyn`.

*Decisions met here:* 68.1, 73.3, 75.6, 75.10, 77.11, 77.13, 78.4.

### C. Krökta skott (8 min): Right nine times from `Övningen`, or Left twice

From its files:
- **The briefing says:** a turret stands behind the heavy planet Svartklotet, with its radar mast beside it, and wherever it sees you it jams your weapons. Only in the planet's shadow does the cannon work, and from there no straight shot gets through. But shots fall as everything else: aim just outside the planet's rim and let gravity bend them round it. Keep your distance to Svartklotet: near the surface it pulls harder than the engine. The brake (comma) helps you stand still where you aim.
- **Winning:** the turret destroyed (`[ ] Slå ut tornet bakom Svartklotet`). Optional: its radar mast first (`( ) Slå ut radarmasten innan tornet (valfritt)`).
- **Clock, lives, equipment:** 120 s, three lives, the brake (it was the afterburner; decision 77.9).
- **Stars:** two within 75 s and 60 damage; three within 43 s, 7 fuel and 10 damage.
- **The scripted run: 31.9 s, fuel 5.1, no damage.** It was 15.4 s with the other ship, which is 0.2 mass units heavier: so much does a machine's time for this mission hang on small things (`0077`).
- **What the mission critic measured** (round 1, on the mission as it was): the aim that hits is 0.65° wide at 1 044 e, and with the nose held the ship may stand 9 e wrong in all. The script brings the nose there with taps of one frame. The critic's estimate: very hard, and three stars out of reach; a person would have to drift across the aim with the fire key held.

**What to look for, and to try.**
- **Finding the aim.** Can you see where your shots go, and correct by them? After some time the display should give `> Gå närmare skuggans kant och sikta lite längre ut från planeten. …`
- **Where the turret sees you:** `> Här ser tornet dig, och dina vapen är utstörda. …`, and the cannon does nothing. The ship starts in the shadow. Is it clear where the shadow ends (decision 76.3)?
- **The close defence** is new: a zone 260 e round the turret that burns a ship down before it gets there, with `> Tornets närförsvar bränner ned allt som flyger nära. …` (decision 77.3).
- **The planet's ground** is new too: a ship that comes to rest on Svartklotet is lost within three seconds and comes back in the shadow. Before, it stood there to the clock. Try it once, with a life to spare (telemetry, question 1; decision 73.6).
- **No points for the bent shot.** A curved shot that hits the turret gives no `Krökt skott`: only a hit on a ship counts, and the shots turn at most 27.7° of the 30° asked. Did you expect points (decision 77.12)?
- **Stop after eight minutes, won or not.** Note the tries, and whether any shot hit.

*Decisions met here:* 67.3, 70.6, 73.6, 76.3, 76.4, 76.5, 77.3, 77.4, 77.9, 77.10, 77.12, 77.14.

### D. Tjuven (8 min): Right ten times from `Övningen`, or Left once

From its files:
- **The briefing says:** the vault lies behind the barrier, and three guards listen for engines. An engine that burns they hear far off; a ship that glides with its engine out they notice only close by. Take a run-up in the west, aim the glide and let go of the thrust before the hearing range. Straight on it cannot be done: only the planet Smygklotet can bend your way round the barrier's end and down into the vault. Touch the thrust inside the hearing range and the mission is lost. The map is shown with N, and the faint line from the ship shows the glide's next seconds. The weapons are locked here. The comma key is the afterburner, not the brake, and it is heard as far as the engine.
- **Winning:** in the vault (`[ ] Glid in i valvet bakom spärren`), never heard (`[ ] Bli inte hörd: ingen motor innanför hörhållet`). Optional: a sling round Smygklotet (`( ) Runda Smygklotet på nära håll (valfritt)`).
- **Clock, lives, equipment:** 120 s, three lives, the afterburner. No weapon fires on the level: the guards could be shot before (decision 77.1).
- **Stars:** two within 75 s and 60 damage; three within 37 s, 3.5 fuel and 10 damage. The fuel is shown with one decimal here.
- **The scripted run: 26.9 s, fuel 2.4, no damage. A machine's time.**
- **What the mission critic measured** (round 1): where the script lets go, at 188 e/s, the glide ends in the vault for headings about 3° wide, and 5 % more or less speed misses. Of 915 pairs of nose and burn from the start, 14 glide in. The critic's estimate: the mission fewest players will finish. The glide is about 20 s; the predicted path shows 6 s (decision 76.6). The guards hear an engine at 1 800 e and see a gliding ship at 600 e; one zone, a little outside one guard's range, is drawn (decision 76.8).

**What to look for, and to try.**
- **The first text:** `> Ta sats västerifrån mot luckan norr om spärren, i ungefär 200. Släpp gasen före hörhållet och låt Smygklotet styra.` Then, at the hearing range, `> Hörhållet! Släpp gasen nu och glid. …`
- **A glide that misses** ends on the planet (its ground takes the ship: a life, and a new try), in a guard's sight (the mission is lost at once) or on the wall.
- **A second try** (telemetry, question 2). After a glide that has missed and left you drifting inside the hearing range: can you still win? Do you know that you cannot? How did you get to try again: `Börja om uppdraget`, the thrust key (which loses at once, and then `Försök igen`), or waiting for the clock?
- **The hint for a miss:** `> För snäv sväng? Sikta längre norrut. För vid? Sikta närmare spärrens ände, eller glid långsammare.` Did it come, and did it help?
- **Stop after eight minutes, won or not.** Note the tries, and how near the best one came.

*Decisions met here:* 67.5, 73.6, 76.6, 76.8, 77.1, 77.10, 77.13, 78.3.

**Answer questions 4 and 5 now.**

## 5. The core: build a mission in the editor (25 min)

**This part decides** the second half of the plan's check: question 3.

The recipe builds a small mission on a new level: fly to a zone, carry a cargo there, and stay alive. One event shows a text at the start. The other opens a door, saves a checkpoint and counts when the ship comes into the zone. **No shipped level has a door** (P5), so this is also where you see one.

Every word and key below is read from the code, the texts and the editor's tests. I have not worked the window. Where the editor does something else, note it and go on your own way: a mission of your own design counts as well.

**Before you begin.**
- The tools are buttons in the tool bar, and each has a key. So have `Provspela` (F5) and `Ångra` (Ctrl+Z, or Cmd+Z).
- A typed value is taken when you press Enter in its field, or click elsewhere.
- **After you type in a field, the keyboard stays in that field.** Until you press Esc once, or click on the canvas, the tool keys, F5 and Ctrl+Z do nothing. The buttons always work: when a key does nothing, click the button. **Press Esc once only.** A second Esc puts the tool in hand away, so the mission's page goes (J brings it back); with no tool in hand and nothing chosen, Esc leaves the editor.
- Errors in the list `Fel och varningar` that begin `Fel: mission:` are in English.

**A. The level (3 min).**
1. In the main menu choose `Editor` (Down twice, Enter). If a level is open, press Ctrl+N; with changes not saved, the first press only warns. The title says `Editor: ny bana`. The new level has four start points and nothing else. A test play starts from the first: the one at the left, nose to the right.
2. **A zone.** Press Z (`Zon`). Click four corners of a square a good way to the right of the left start point, and press Enter. It is named `zone-1`.
3. **A door.** Press D (`Dörr`). Click once between the start point and the zone, well clear of both. A closed door, 300 e long, appears: `door-1`.
4. **A cargo.** Press X (`Last`). Click once a short way from the left start point, outside the zone and away from the door: `cargo-1`.

**B. The mission and three goals (7 min).**
1. Press J (`Uppdrag`). The panel's title says `Uppdrag: Banan har inget uppdrag.` Click `Nytt uppdrag`. The title becomes `Uppdrag: New mission`.
2. **Goal 1.** Click `Nytt mål`. The row `Del` says `mål: goal-1`, and `Mål` says `nå en plats`. At the bottom, `Klick i banan väljer` says `Plats`. Click inside the zone on the canvas. The line under the canvas says `Plats: zone-1.`, and the zone is ringed. In `Text`, type `Flyg till zonen` and press Enter.
3. **Goal 2.** Click `Nytt mål`. In `Mål` choose `leverera last`. In `Last`, tick `cargo-1`. In `Zon`, choose `zone-1`. In `Text`, type `Lämna lasten i zonen`.
   - Or by clicking in the level: `Klick i banan väljer` says `Last`; click the cargo. Change it to `Zon`; click the zone.
4. **Goal 3.** Click `Nytt mål`. In `Mål` choose `överleva`. Set `Sekunder` to 20. Untick `Obligatoriskt`. In `Text`, type `Håll dig vid liv i 20 sekunder`.

**C. A text, two counters and two events (8 min).**
1. In `Del` choose `texter och namn`. Click `Ny text`. In `Text 1: Text` type `Haka i lasten med Enter och bär den till zonen.` Keep it under 125 characters: the display does not wrap, and cuts a longer line with `...` (decision 73.9). Try an å, ä or ö.
2. Click `Ny räknare` twice: `counter-1` and `counter-2`.
3. **Event 1.** Click `Ny händelse`. `Del` says `händelse: event-1`, and `När: Utlösare` says `uppdraget börjar`. Click `Ny åtgärd`. `Gör 1: Åtgärd` says `visa en text`; in `Gör 1: Text` choose `text-1`.
   - *Optional, for a sound:* click `Ny åtgärd` again, and in `Gör 2: Åtgärd` choose `spela ett ljud eller byt musik`. It starts as the sound `explosion`.
4. **Event 2.** Click `Ny händelse`: `event-2`.
   - In `När: Utlösare` choose `något går in i eller ut ur en zon`. In `När: Zon` choose `zone-1`. Leave `När: Vem` at `ingen`, which means the player, and `När: In eller ut` at `in`.
   - Click `Ny åtgärd`. In `Gör 1: Åtgärd` choose `öppna eller stäng en dörr`. In `Gör 1: Dörr` choose `door-1`. `Gör 1: Hur` says `öppna`.
   - Click `Ny åtgärd`. In `Gör 2: Åtgärd` choose `spara en kontrollpunkt`. In `Klick i banan väljer` choose `Gör 2: plats`, and click an empty spot inside the zone. The line under the canvas says `Gör 2: plats: …, ….`, and a cross marks the place.
   - Click `Ny åtgärd`. In `Gör 3: Åtgärd` choose `ändra en räknare`. In `Gör 3: Räknare` choose `counter-2`. `Gör 3: Hur` says `lägg till`, and `Gör 3: Värde` 1.
5. In `Del` choose `uppdraget`. Set `Namn` to `W7-provet`. Type a line in `Genomgång`.
6. Look at `Fel och varningar`. It should have no line that begins `Fel:`. A line clicked there takes you to the goal or event it is about.

**D. Save (1 min).** Under the list of files is a text field with the button `Spara som egen`. Type `w7-prov` and click the button. The line under the canvas should say `Sparad som banor/w7-prov.json med uppdraget uppdrag/w7-prov.json.` Both files lie in the game's folder, `~/.fysix2/banor/` and `~/.fysix2/uppdrag/`. Own missions have a folder of their own now (it was `missions/`), so a shipped mission's name is safe to use (decision 78.1). The title should read `Editor: banor/w7-prov.json, uppdrag/w7-prov.json`.

**E. Test play with the panel, and an event set off by hand (4 min).**
1. Press F5, or click `Provspela`. The display shows your text being typed and the three goals. In the upper right corner is the panel, roughly so (a goal that is counted also shows how far it has come):

   ```
   Provspel
   Tid 0.0 s   Bränsle 0
   Toppfart 0 e/s   Skada 0
   Mål:
     goal-1: pågår
     goal-2: pågår (0 av 1)
     goal-3: pågår
   Räknare:
     counter-1 = 0
     counter-2 = 0
   Utlösta händelser:
     0.0 s  event-1
   F6 F7 väljer, F8 utlöser: event-1
   ```

   Does the panel fit in the pane, and does it lie clear of the display's own lines (image review, B2)?
2. Fly to where you can see the door. Press F7 once: the last line says `… event-2`. Press F8. On a Mac's keyboard these may need the fn key.
   - The door should draw back into its end over three seconds. What is out of it is a wall with yellow stripes. A yellow chevron at its end points the way the end moves. A faint outline shows where the door can come: do you see it, once the door is open (image review, N2)? It makes no sound.
   - The panel should add `… s  event-2 (för hand)`, and `counter-2 = 1` while `counter-1` stays 0.
   - Hold N: the map should draw the door as far as it is out. If N does nothing in a test play, note it.
3. Fly to the cargo, press Enter to hook it, carry it into the zone, and press Enter again to let go.
   - `goal-1` and `goal-2` should turn to `nått`.
   - Coming into the zone should **not** set `event-2` off again: it happens once, and you have set it off (decision 71.2).
   - The test play ends by itself two seconds after the mission is won. Esc ends it sooner.

**F. A test play from the checkpoint (1 min).** Do this before G: opening a file lets the checkpoint go. Back in the editor, with `Del` at `uppdraget`, scroll down. Before any checkpoint was saved, the row there said `Inget provspel har sparat en kontrollpunkt än.` Now it should be a button that says how far in the checkpoint was saved, such as `Provspela från kontrollpunkten 12.3 s in`. Click it.
- The play should begin at the moment you pressed F8: the panel's time is that time, the door is open, `counter-2 = 1`, and both events are in the list, `event-2 (för hand)` among them.
- The ship is where it was at that moment, not at the checkpoint's cross (decision 71.4).
- If the line under the canvas says `Provspelet når inte längre kontrollpunkten …`, note it.

**G. Open it again (1 min).** Click `Ny`, or press Ctrl+N. In the list of files choose `uppdrag/w7-prov.json (eget uppdrag)` and click `Öppna`.
- The line under the canvas says `Öppnade uppdrag/w7-prov.json.`, the mission tool is in hand, and `Del` lists your three goals and two events.
- The box of the list of files should show the file you opened, and the title both files (image review, N6).
- With `Del` at `uppdraget`, the checkpoint's row is words again, not a button: the checkpoint went with the mission it was saved in.

**Answer question 3 now, and T12–T16 and T30.**

*Decisions met here:* 67.1, 67.2, 70.13, 71.1–71.8, 73.1, 73.9, 78.1.

---

*Parts 6–8 can be done in any order.*

## 6. The campaign tool (10 min, optional)

**This part decides nothing.** It informs T17, T30 and decisions 74.1–74.12, 70.2, 71.1 and 78.1.

**The shipped campaign (2 min).** The image review rejected this page at the gate: with eleven missions, what opens mission 5 and later could not be reached. It has been rebuilt.
1. In the editor's list of files choose `campaigns/stjarnvagen.json (kampanj)` and click `Öppna`. The campaign tool is taken in hand, and the title should read `Editor: kampanjen Stjärnvägen, campaigns/stjarnvagen.json`.
2. Scroll the panel to `Uppdrag 5: Öppnas av` and on to `Uppdrag 11`. Each has a box for every other mission, wrapped onto lines under the label. Is every box in view, with its name whole? `4: Budet` should be ticked for missions 5 and 9.
3. Tick and untick a box of mission 9, to see that it can be clicked. Do not save.

**Your own campaign (8 min).**
1. Scroll to the bottom of the page and click `Ny kampanj`. If you changed a box above, the first click only warns. (With no campaign open: press 1, the digit in the top row, or click `Kampanj` in the tool bar; the panel's title says `Kampanj: Ingen kampanj är öppen.`)
2. In `Namn` type `W7-kampanjen` and press Enter. In `Beskrivning` type a line. The title should now name the campaign, with `inte sparad` in the file's place and `(ändrad)` after it.
3. In `Lägg till uppdrag` choose `Övningen (missions/ovningen.json)`. Then choose your own, last in the list: `W7-provet (uppdrag/w7-prov.json)`. The page now has `Uppdrag 1` and `Uppdrag 2`.
4. Under `Uppdrag 2: Öppnas av`, tick `1: Övningen`.
5. Click `Spara kampanjen`. The line under the canvas should say `Kampanjen är sparad som kampanjer/w7-kampanjen.json.` The tool bar's `Spara` still saves the level.
6. **The check.** Click `Uppdrag 2: Flytta upp`. `Fel och varningar` should begin with a line `Fel: campaign: …`: a mission cannot be opened by one that comes after it. Press Ctrl+Z, or click `Ångra`. With the campaign tool in hand, undo is the campaign's.
7. **Open it again.** In the list of files choose `kampanjer/w7-kampanjen.json (egen kampanj)` and click `Öppna`. What does the box of the list show, and the title?
8. Leave the editor and look at the setup. **The game offers neither your mission nor your campaign** (decisions 71.1 and 74.1).

## 7. The other six missions (optional, about 7 min each)

**This part decides nothing.** It informs questions 6 and 7, T23, T24, T26, T27, T31, T32, and the decisions in the last column.

With the tester's file in place (part 4 A), fly any of them from the menu. Take each branch in its order if you want to judge whether it rises: Bogseringen, Kometen, Bärgning, Samlaren; and Rivningen, then the two of part 4. For each mission, answer the four lines under the table.

**Every scripted time below is a machine's.** The script reads the world, works out its aim and never hesitates. It shows that the keys can do it, not that a person will. The three-star limits are the script's numbers with at least a quarter to spare. The clocks are 2.5 to 4.5 times the scripted run; they were 3 to 11 times (decision 77.10). All numbers are from the mission files and `0077`'s table.

| No. in the list | Mission; Right presses from `Övningen` | The briefing, in short | Winning; optional goal | Clock; lives; equipment | Two stars; three stars | Scripted run | Decisions |
|---|---|---|---|---|---|---|---|
| 1 | Övningen; 0 | Part 2 | Six steps | none; 99; brake, no bombs, endless fuel | 300 s, damage 100; 120 s, damage 30 | 72.0 s | part 2 |
| 2 | Slungan; 1 | Part 3 | Part 3 | 125 s; 3; afterburner, no bombs, endless fuel | 120 s, damage 60; 61 s, damage 10 | 45.8 s | part 3 |
| 3 | Snålskjuts; 2 | Reach the lane Fyrleden in the north at 450 or more, having burnt at most 2.5 fuel: the gauge must not show under 98. Straight on is not enough. A push south, fall under the giant Jätten, burn the rest nearest it. The map is on N, and the faint line shows where you are going. The weapons are locked on the whole level | In the lane at 450 on 2.5 fuel; round Jätten at close range | 90 s; 1; brake; no weapon fires | 80 s, damage 50; 45 s, damage 20 | 34.2 s, fuel 2.4 | 73.5, 73.6, 77.1, 77.13 |
| 4 | Budet; 3 | Part 4 B | Part 4 B | 130 s; 3; brake | 100 s, damage 60; 55 s, fuel 9, damage 10 | 40.5 s, fuel 6.5 | part 4 |
| 5 | Bogseringen; 4 | A damaged ship falls toward Blyklotet. Hook the wreck and tow it to the yard. It weighs more than twice your ship; with it in tow the engine gives a third, and a tether yanked taut breaks. Lie alongside at its speed, thrust gently until the tether is taut, then pull. Do not wait. Tether Enter, brake comma | The wreck left in the yard; it neither strikes the planet nor takes new damage | 130 s; 3; brake | 100 s, damage 60; 44 s, fuel 21, damage 10 | 32.5 s, fuel 15.8 | 75.2, 75.3, 75.6 |
| 6 | Kometen; 5 | A probe sits on the comet that circles the star Glöden, and it must come home to the station. The comet goes faster than a landing allows: catch up with it and match its speed. Sink to its surface nose up, with the engine off for the last stretch. Hook the probe, lift, carry it home and let go over the drop. The map is on N. Tether Enter, brake comma | Landed on the comet, then the probe left at the drop (shown after the landing); on the comet within 40 s | 180 s; 3; brake | 150 s, damage 60; 62 s, fuel 19, damage 10 | 44.4 s, fuel 13.6 | 68.1, 70.6, 75.5, 75.6 |
| 7 | Bärgning; 6 | The liner Aurora lies knocked out at the edge of the star Härden's pull. When you arrive, or as soon as a capsule leaves the ship, it sends out its three capsules, which fall toward the star, slowly at first. One that reaches the star loses the mission. Fetch them one at a time with the tether, the one nearest the star first, and let go of each in the sick bay. Tether Enter, brake comma | All three left in the sick bay; none of them damaged | 150 s; 3; brake | 130 s, damage 80; 82 s, fuel 41, damage 20 | 58.7 s, fuel 29.5 | 75.1, 75.3 |
| 8 | Samlaren; 7 | A ring of crystals lies so deep round the gas giant Dimjätten that it pulls harder than the engine: who stops there sinks. Fly an orbit instead: come in at a slant, keep your sideways speed and let the giant bend your way through the ring. Then thrust along your way until the orbit carries you out, and fly home. A ship the giant takes with crystals on board takes the mission with it; an empty one costs a life. The brake (comma) does not help at the ring | Six crystals brought home to the base; a whole lap round the giant | 150 s; 3; brake | 120 s, damage 60; 54 s, fuel 12, damage 10 | 38.8 s, fuel 8.0 | 67.4, 75.4, 75.7, 77.6 |
| 9 | Rivningen; 8 | The depot is a closed bunker: no cannon gets in. But pressure waves go through walls: one bomb on the middle of the west wall sets off a row of barrels that leads to the reactor and the store. The guard turret covers the west side and does not see you from the north. Drop the bomb from a distance, turn and light the afterburner: the reactor's wave destroys whoever is still by the wall. A ship the wave takes loses the mission. Three bombs. The bomb is dropped with minus (`-`), the afterburner lit with comma | The reactor and the store destroyed, and no ship lost in the six seconds after the reactor goes; the guard turret destroyed before the reactor goes | 110 s; 2; afterburner; three bombs | 90 s, damage 60; 46 s, fuel 52, damage 10 | 34.4 s, fuel 39.4 | 76.1, 76.7, 76.9, 77.5, 77.7 |
| 10 | Krökta skott; 9 | Part 4 C | Part 4 C | 120 s; 3; brake | 75 s, damage 60; 43 s, fuel 7, damage 10 | 31.9 s, fuel 5.1 | part 4 |
| 11 | Tjuven; 10 | Part 4 D | Part 4 D | 120 s; 3; afterburner; no weapon fires | 75 s, damage 60; 37 s, fuel 3.5, damage 10 | 26.9 s, fuel 2.4 | part 4 |

For each mission you fly:

```
Mission:          Tries:      Won: (yes / no)      Stars and line:
From the briefing and the texts alone, I knew what to do: (yes / partly: what was unclear / no)
Doable for a person: (easy / about right / hard but fair / not doable: why)
The star limits: (too strict / about right / too loose / cannot say)
The clock: (never thought of it / pressed me / too short)        Lives lost:
Fun: (1 not at all … 5 very)          Hardest thing:
```

**What the builders and reviewers flag for a person, by mission.**
- **Snålskjuts.** One life. Burning more than the goal allows loses the mission at once, and striking the giant ends it. Since the third mission review (`0077`, its third addendum) a try that can no longer be won the mission's way also ends, six seconds after the board says why: the ship came out of the giant's pull below 450 (`> Ute ur Jättens drag i under 450. …`), fell back toward the giant after its pass (`> Skeppet missade fyrleden …`), or came into the lane below 450 (`> In i fyrleden i under 450 …`). Not every failure: a ship that stays in the giant's pull on a wide closed orbit, never back within 3 000 e of its middle nor out beyond 4 000 e, can still wait for the clock (90 s); none was flown. The fuel limit is not on the display: you read it off `Bränsle`, which shows whole numbers (decision 73.5), and the text before the burn says that the meter may show 98, not 97. The critic measured that a first push of 0.7 to 1.1 s wins, 0.3 s falls into the giant, and 1.3 s or more comes to the lane too slow. **A second try** (telemetry, question 2): after a burn at the wrong time, can you still win, do you know that you cannot, and how do you try again? The ship now starts with its nose south, the way of the first push.
- **Bogseringen.** The planet's pull now reaches farther, so the wreck is hooked where the pull is a real share of what the engine gives in tow. Left alone, the wreck passes the line where the tow cannot hold after 24 s (`0077`). A wreck that strikes the planet is put back and the mission goes on (decision 75.2). Did you feel the planet pull at the wreck?
- **Kometen.** The critic found the landing kinder than the briefing: it landed from half the comet's speed (N1). Is that your experience? Look for `> Landad! Sonden ligger intill. …` and `Landning på rörlig kropp! +100`. **Two things in the simulation changed here:** hopping on the comet gives the stunt once, until the ship has left the comet; and a probe that is lost is no longer put back while the comet lies over its place (`> Sonden kom bort och ligger åter i kometens bana. …`). With the probe in tow the ship is heavier; `Massa` and `Acceleration` on the display may show it. I did not check that they do.
- **Bärgning.** The capsules jump from the liner to where they fall from, when you arrive or as soon as one leaves the liner's zone (decision 75.1). The critic measured, on the mission as it was, that they fall into the star after 36, 57 and 91 s. `0077` says of one thing that it is "not flown, and plausible": holding a falling capsule up with shots. If you think of it, try it.
- **Samlaren.** Can a person hold an orbit where the engine cannot hold the ship? The critic measured that the orbit must pass within about 20 e of the ring, at 477 e/s. A ship lost with crystals on board now loses the mission; an empty one costs a life (decision 77.6). The brake sinks the ship at the ring.
- **Rivningen.** Is `-` the key that drops the bomb on your keyboard, as the texts say (P20)? Staying where you bombed from is now the end, with a life left or not, and a clean flight needs the afterburner (decision 77.7). A pilot who flees on the engine alone lives, by `0077`, with fewer stars. The guard turret must go before the reactor for the optional goal. **Running dry** (telemetry, question 1): here the afterburner still empties the tank. If it does: what can you do then, and how long do you wait?

**The mission critic's round 2.** Its questions are not written yet. They go in the marked place at the end of section 9.

## 8. Extras (optional, 25 min)

**This part decides nothing.** Each item informs a check or a decision.

1. **A cargo that breaks (T10; decision 68.1).** In Budet, let go of the box at speed above the planet, or knock it against a wall. It should break without a blast and stand on the quay again: `> Lådan gick förlorad och står åter på lastkajen.` With more than 60 damage the mission is lost.
2. **A heavy pick-up with the afterburner (flight-lab B3).** In the editor, press V, click your cargo, and set `Massa` to 20. In `Uppdrag`, `Del` `uppdraget`, set `Utrustning` to `Efterbrännare`. Test play: hook the cargo with slack in the tether and hit the comma key. In the judge's runs the tether broke with 30 e of slack or more. Does it feel fair? Does the tether's colour warn you in time (flight-lab N2)?
3. **Towing in a duel (flight-lab N7, N9).** In a duel against a bot or a person, fly beside the other ship and press Enter. Is being towed, or towing, any fun? The towed ship cannot let go; it can only tear loose by dashing past. And with a cargo in tow anywhere: when you stop dead, your own cargo arrives after you. The judge's ship was destroyed by its cargo that way. Fair?
4. **Renaming and removing (T19).** In your mission, press V, click the zone, and change `Namn` to `målzon`. Press J: goal 1's `Plats` should say `målzon`. Press V, click the door, and press Delete: the line under the canvas should say `Uppdraget nämner door-1, som inte längre finns i banan; se felen.` Press Ctrl+Z.
5. **A star from a test play (T20).** In `Uppdrag`, `Del` `uppdraget`, click `Ny stjärna`. `Stjärna 1: Tid` starts at 300. Set it from the `Tid` your test play showed.
6. **The rule set (T21; decisions 73.4, 76.10 and 78.2).** A mission can no longer be started under `Klassisk`. In the setup, set `Läge` to `Duell` and `Regler` to `Klassisk`; go back to `Uppdrag`: `Regler` should say `Modern`, dimmed, and no key should change it. Back at `Duell` it should still say `Klassisk`. Is one rule set for every mission what you want?
7. **A shipped mission in the editor (decision 73.1).** Open `missions/budet.json (uppdrag)` and look through its goals and events in `Del`. Does it look like something built there? F5 test plays it: without briefing, results, stars or recording.
8. **Stunts in a duel and in the Waves (T25; telemetry, question 3).** Fly a duel on Tvillingarna or Månringen, then the Waves. Do `Slunga! +100` and a near pass in the same breath read as praise or as clutter? Did you ever get the speed bonus without the text, or the text without the bonus? Did you fly a lap, and know why?
9. **Running dry (T23; telemetry, question 1).** In Rivningen or Tjuven, hold the comma key until `Bränsle` shows 0. What can you do then? Note how long you would wait for the clock, and whether `Börja om uppdraget` was where you looked.
10. **The smallest window (T22; decisions 70.10 and 70.11).** Drag the window as small as it goes: it should stop at 1024 × 640. In the setup, mode `Uppdrag`, mission `Övningen`: the briefing under the rows should show four of its six lines and `(2 rader till får inte plats)`; the whole text is on the board when you start. Go through the eleven missions as in part 3: does anything overlap or run out?
11. **A timer and a camera move (decision 67.6; FX_R08.13).** No shipped mission has either. In your own mission: `Ny tidräknare` under `texter och namn`, an event that starts it, and another that starts it again while it runs; the panel shows `… s kvar`. Today the timer starts its time anew. And an action that moves the camera: how does the move look?

## 9. Questions

**The check.** Answer these first.

1. **The beginner.** Did they complete Övningen? (yes, in … minutes, without help / yes, but with help at step …: what / no: stopped at step … after … minutes)
2. **A beginner?** Was the player a beginner as section "Decided in advance" defines one? (yes / no: why)
3. **Your mission.** Did you build a mission with three goals and two events, save it, open it again and test play it? (yes, by the recipe / yes, my own way / no: stuck at …) And building it was: (easy / fine with the recipe / hard work / not possible)

**The missions.**

4. **Slungan.** Tries: … Won: (yes / no) Stars: … It was: (too easy / about right / hard but fair / not doable). The wait for the moon was: (fine / too long). Fun: (1 … 5)
5. **The three of part 4,** one line each: Budet, Krökta skott, Tjuven. Tries: … Won: (yes / no; in the time given?) Stars: … It was: (too easy / about right / hard but fair / not doable by a person: why). Fun: (1 … 5)
6. **The order.** Of the missions you flew, does the difficulty rise along each branch? Is Budet the right place for the campaign to fork? (yes / uneven: which is out of place / cannot say) Flown: …
7. What did you miss most, or what bothered you most? (one sentence is enough)

**The checks.** Answer the ones whose part you did.

- **T1 The tutorial's texts.** Could each step be understood from its one line? Was any line cut off at the pane's edge? Were 40 characters a second easy to read? Were the keys named in steps 1–3 enough?
- **T2 The brake.** How did the beginner stop in step 3? Did the briefing's words for the Down arrow, `nedåtpil vänder nosen bakåt, mot färden`, read right (P1)?
- **T3 The length.** Was the tutorial the right length for a beginner? (too short / about right / too long) Was any step much harder than the others? Did the new hint of step 5 work?
- **T4 The board.** Did you hear the click for each character? (yes / no) Is it pleasant, at the briefing, in play and in the summary? (yes / tiring / too loud / too quiet)
- **T5 The briefing.** Enter starts the mission before the text is typed out, and the briefings now take 11 to 18 seconds to type. Did you, or the beginner, skip text you wanted? Was the whole text there, well wrapped?
- **T6 The campaign.** Could you see at a glance what is won, what is open and what is locked? Do `*` and `·` read as stars? Did the list stand whole beside the rows for each of the eleven missions? Did you understand from the list that there are two branches?
- **T7 Stars.** Did the results show the stars you expected? The limits now stand in the setup, under the campaign's list, and the results say what the next star asks (P6). Did you find them? Are they where you want them? Did a time rounded up ever puzzle you?
- **T8 The map.** Did it show the whole level, the moon where it was, its orbit, the goal and your ship? Could you find yourself at once? Is holding the key right while you fly? On your own level: did it show the door?
- **T9 Aerobatics.** Did `Slunga! +100` and the others appear when you flew them? Did you notice them while flying? Did they feel earned, also for a straight, slow pass?
- **T10 Cargo.** Could you tell the cargo from the yellow crossed container? Did it swing and drag as something with weight? Was breaking it fair?
- **T11 The tether.** Was hooking easy to do at the right moment? Could you read the tether's slack, and its colours before it broke? Did it break when you expected? The rope feels: (dead / a little springy / like a rubber band)
- **T12 The forms.** Where did you get stuck? Did the drop-down lists offer what you expected? Did a click in the level choose the right thing?
- **T13 The panel.** Could you read it while flying? Did it fit, clear of the display? Did it show the goals, both counters with their own values, and the events in order?
- **T14 An event by hand.** Did F6, F7 and F8 work? Did they need fn? Did the event happen, marked `(för hand)`?
- **T15 The door.** Could you tell the door from a wall, and see that it moved and which way? Could you see where an open door will come? Did you miss a sound?
- **T16 The checkpoint.** Did the button say how far in the checkpoint was saved, and did the play start where you expected? Was the button where you looked for it?
- **T17 The campaign tool.** In Stjärnvägen: could you see and click what opens mission 5 and later? In your own: did adding, ordering, unlocking and saving work as you expected? Was it clear that `Spara` saves the level and `Spara kampanjen` the campaign?
- **T18 Sounds.** Hooking, a tether breaking, a goal reached, a stunt, and a mission won or lost make no sound of their own (P12). Which did you miss?
- **T19 Names.** Did the rename follow into the mission, and did removing the door warn you?
- **T20 Star limits from a test play.** Were the panel's numbers enough to set a limit by?
- **T21 The rule set.** `Regler` is fixed at `Modern` for a mission. Is that right, or should a mission say its own rule set, or the player choose?
- **T22 The screen.** Your screen and window size: … Was any text cut off, overlapping or too small: on the display, in the campaign's list, in the editor's panel? At the smallest window? With a gamepad, if you tried one: what could you not do?
- **T23 Stranded and dry.** In Slungan: did the tank ever empty? In Krökta skott: was a ship at rest on the planet taken and brought back? In Rivningen or Tjuven with an empty tank: what could you do, and how long would you have waited?
- **T24 A second try.** In Snålskjuts and Tjuven, after one early mistake: could you still win? Did you know that you could not? How did you get to try again?
- **T25 Stunts in a duel and the Waves.** Praise or clutter? A bonus without the text, or the text without the bonus? A lap, and did you know why?
- **T26 Stars, clocks and lives.** Is three stars within reach anywhere? Where? Did a clock ever press you, or end a try you could have won? Did you lose a life in Budet, Bogseringen, Bärgning or Kometen, where random flight never did?
- **T27 Where the campaign bites.** Which mission stopped you, or would stop a new player? Is Krökta skott's turret fair to someone who has not yet found the planet's shadow?
- **T28 The target.** In the tutorial's first step: did the beginner see that there is a thing there to hit?
- **T29 The pause and the results.** Did you find `Börja om uppdraget`? Did you, or the beginner, ever choose it by mistake? Should it ask first? After a win, is `Nästa uppdrag` the right first row? Are the words right: `Försök igen`, `Flyg igen`, `Börja om uppdraget`, `Avbryt matchen`?
- **T30 The editor's title and file box.** After opening a mission and a campaign from the list: did the box show the file you opened? Did the title tell you what you were editing?
- **T31 By hand.** Krökta skott's aim, Tjuven's glide, Samlaren's orbit, Kometen's landing, Snålskjuts' push: which could you find by hand, and how did you find it? Which rests on knowing the answer beforehand?
- **T32 Locked weapons, belts and zones.** Where the weapons are locked (the tutorial east of the hall, Snålskjuts, Tjuven): did you try to fire, and understand why nothing happened? Did you see the belts in Budet and the turret's close defence before you were in them? Is the fiction good enough?

**Where the reviewers' questions are answered.** Each reviewer left questions that only play can answer. The telemetry's and the image review's were written for the build as it was; where the build has changed, the step says what is asked now.

| From | The question | Where you meet it | Answer under |
|---|---|---|---|
| Telemetry 1 (`telemetri.md`, section 7) | Running dry, and standing on the planet in Krökta skott | Slungan's tank no longer empties: part 3, "The tank". Krökta skott's ground now takes the ship: part 4 C. A dry tank is still possible in Rivningen and Tjuven: part 7, part 8.9 | T23 |
| Telemetry 2 | A second try after one early mistake in Snålskjuts and Tjuven | Part 4 D; part 7, Snålskjuts | T24 |
| Telemetry 3 | Stunts on the display in a duel and the Waves; points expected in Krökta skott | Part 8.8; part 4 C | T25, T9 |
| Telemetry 4 | Stars, clocks and lives after each mission. Its numbers are older: the third stars are now 43 s in Krökta skott and 61 s in Slungan, and the clocks are shorter | The lines under each mission in parts 3, 4 and 7 | T26 |
| Telemetry 5 | Where the campaign bites; is Krökta skott's turret fair. The order has changed since: two branches | Parts 4 and 7 | T27, question 6 |
| Image review 1 (`bilder-grind.md`, "What a person must check in play") | The setup with each of the eleven missions chosen: the campaign's list readable to its end | Part 3, step 5; part 8.10 | T6 |
| Image review 2 | The campaign tool on Stjärnvägen: what opens mission 5 and later | Part 6, the shipped campaign | T17 |
| Image review 3 | A door opening and closing: the chevron; where an open door will come | Part 5 E 2 | T15 |
| Image review 4 | A cargo on the tether: slack, taut, yellow and red before it breaks | Part 4 B; part 7, Bogseringen; part 8.2 | T11 |
| Image review 5 | A test play of a mission: the panel fits, clear of the display | Part 5 E 1 | T13 |
| Image review 6 | A mission won: the summary typed out, the stars, the stars in the list afterwards | Part 3, "After it" | T7 |
| Image review 7 | The briefing: the whole text, its wrapping, the typing sound, 40 characters a second | Part 3, the briefing | T4, T5 |
| Image review 8 | The map, also on a level with a moon and one with doors | Part 3 (the moon); part 5 E 2 (the door) | T8 |
| Image review 9 | The tutorial's first step: the target seen as a thing to shoot | Part 2, step 1 | T28 |
| Image review 10 | The editor's file box after opening a mission and a campaign by hand | Part 5 G; part 6 | T30 |
| Requirements audit (`krav-runda-2.md`, section 7) | What rests on a person, requirement by requirement | Section 11, the second table | questions 1–3 and the checks named there |
| Flight-lab judge (`flyglabb.md`, summary and notes) | Does a cargo on a rope feel like a cargo; can a person hold Samlaren's orbit and land on the comet; does a `Slunga!` for a straight slow pass feel earned; a ship rammed by its own cargo; waves through walls | Part 4 B; part 7, Samlaren, Kometen and Rivningen; part 8.3 | T9, T10, T11, T31; decisions 70.6 and 76.7 |
| Flight-lab judge (`flyglabb-vajer.md`) | The heavy pick-up with the afterburner; the springy rope; towing in a duel | Part 8.2, part 8.3 | T11 |
| Mission critic, round 1 (`banor.md`) | Can a person do it: the estimates of N1–N6 and the tutorial step by step | Part 2, steps 3, 5 and 6; part 4 C and D; part 7 | T3, T26, T27, T31, question 6 |
| Architecture review (`arkitektur-runda-2.md`) | It leaves no question for play. Its N6 is why a recording is tied to its build | Part 3, "The recordings" | — |

**The mission critic's round 2: to be added.** The report was being written when this protocol was checked, and is not in `docs/waves/W7/` at `0559eb2`. When it is there, the playtest leader adds its questions here, numbered M1, M2 …, each with the step where it is met, and corrects the round 1 figures quoted in parts 2, 4 and 7 where round 2 measured anew.

```
M1:
M2:
M3:
```

## 10. Decisions you can give at any time

These are the open questions of the decision notes of W7: every one, none answered. The number is the note and its question: 73.4 is question 4 of `docs/adr/0073`. `0072` has no list of questions. Until you answer, what is built stands.

- **Bold** means that the answer bears on a requirement still in progress (section 11).
- **F** means that a "change it" would change a file format: the mission format 1, the campaign format 1 or the level format 7. Those are best answered before W7's gate freezes them.
- **"Builder's choice in force, question open"** means that a later note has built one of the answers for now, so that the build can go on. It is no answer of yours. Say if you want it otherwise.
- "Same as" means that two notes ask one thing. Both numbers are kept; one answer serves both.
- **New** marks the 31 questions added since the protocol was first written.

| No. | The question | As built | Met in | Same as |
|---|---|---|---|---|
| **67.1** F | FX_R10.01 says a mission is stored in the level file. May it be a file of its own that names its level? | A file of its own: the game's in `missions/`, your own in `uppdrag/` | 5 D | |
| **67.2** | Should a ship that comes back at a checkpoint take the mission's counters, flags, timers and goals back to what was saved there? | Only its place | 2, 5 | |
| 67.3 | A goal to destroy counts an object caught in a body or gone beyond a soft edge as destroyed. Wanted, or should it be put back and the goal wait? | Counted as destroyed | 4 C, 7 (Rivningen) | |
| 67.4 | In a mission only the player takes pickups. Should computer ships take them, at the risk of a mission that cannot be won? | Only the player | 7 (Samlaren) | |
| 67.5 | A guard of the goal `osedd` sees all round. Should guards have a field of view? | All round; farther when the engine burns | 4 D | |
| 67.6 New | An event starts a timer that is already running. Should the timer start its time again, be left to run out, or ring before it starts again? | It starts its time again, and what was left is forgotten | 8.11; no shipped mission has a timer | |
| **68.1** | FX_R07.13: should every object a mission names be put back when lost, without the builder marking it? | The builder marks it; cargo is always put back. Nothing is put back while a body lies over its place | 4 B, 7, 8.1 | |
| 70.1 | Should damage for a star count what the shield took, or only the hull's loss? | Shield and hull together | 3 | 71.6 touches it |
| 70.2 F | Should a campaign be able to open a mission when any one of several is won? | When all those named are won | 3, 6 | 74.7 |
| 70.3 | Progress lies in `framsteg.json`, per profile name and for the player without one, not in the profiles' file. Acceptable as the profile "keeping" its progress (FX_R13.09)? | A file of its own | 3, 4 A | |
| 70.4 | Should Provflygningen and Provkampanjen stay as a practice campaign? | The note's own addendum says this is settled by `0073`: they are test files now, not shipped. Say if you want otherwise | — | |
| 70.5 | Are the stars of Provuppdraget and Provflygningen fair? | Those missions are not shipped any more. The same question of the shipped ones is 73.8, 75.8 and 76.5 | — | |
| 70.6 | What counts as aerobatics, and the points: a sling 100, a near pass 50 (within a quarter of the body's radius), a lap 200, a curved shot 150 (turned 30°; only a hit on a ship), a landing on a moving body 100. The lines and the worth you want? | As listed. A landing on a moving body now counts once until the ship has left the body. A sling and a near pass are judged by where the ship flew, not by what gravity did (flight-lab N2) | 2, 3, 4, 7 | 77.12 touches it |
| 70.7 | The briefing starts on Enter at once, typed out or not, and a retry skips it. Should the first Enter show the whole text, or a retry show the briefing? | Starts at once. `Försök igen`, `Flyg igen` and `Börja om uppdraget` skip it; `Nästa uppdrag` shows the next mission's | 2, 3 | |
| 70.8 | The map is held on a key of its own (N; Tab for player 2), not toggled. Is holding right? Should it be offered from the pause too? | Held; not in the pause | 3 | |
| 70.9 New | The campaign stands to the right of the setup's rows, and a campaign longer than the rows shows the missions round the chosen one. Is that where it should be, or should a mission's setup lose the rows it cannot use (players 2 to 4, lives, equipment, bombs) and give their room to the campaign? | Beside the rows | 3 | |
| 70.10 New | The smallest window is taken as 1024 by 640. Is that the size to support, and should the window refuse to go below it? | **Builder's choice in force, question open:** the window opens at 1280 by 720 and is not let go below 1024 by 640 (`0070`, addendum on the second architecture review) | 1, 8.10 | |
| 70.11 New | A briefing longer than the room under the setup's rows (ten lines at 720, six at 640) is cut there with a count; the whole text is on the board before the mission. Enough, or should the setup scroll it? | Cut, with a count | 3, 8.10 | |
| 70.12 New | Which goals the display shows when not all fit: the first in the mission's order, the rest counted. Should the goals not yet reached come first, or the required ones? | The first in order | — (no shipped mission has more goals than fit: the tutorial has the most, six, and by `0070` a pane has room for 38 lines) | |
| 70.13 New | A test play's panel that is cut shows the beginning of each list. Should the builder be able to page through a list during the test play? | The beginning, and a count | 5 E, with a long mission | |
| 70.14 New | A progress file from a newer game is set aside by an older one, as records, profiles and settings are since W5. The note names this as its question 14 in one sentence, without alternatives | Set aside; the game starts with nothing won and says so | — | |
| 71.1 F | Should the setup offer the player's own missions, as it offers own levels? | Own missions are built, saved and test played in the editor only | 5, 6 | 74.1 |
| 71.2 | An event set off by hand happens without its conditions, and even when it has already happened. Should it judge its conditions and leave a spent event alone? | Always happens | 5 E | |
| 71.3 | A test play from a checkpoint winds the earlier play forward, and is refused when the level or mission has changed so that the play no longer gets there. Acceptable? | Wound forward. Computer pilots start anew at the checkpoint | 5 F | |
| 71.4 | In a test play from a checkpoint the ship is where it was when the checkpoint was saved. Should it be moved to the checkpoint's place? | Where it was | 5 F | |
| 71.5 | The panel's keys are F6, F7 and F8, and cannot be changed. Other keys, or the mouse? | F6, F7, F8 | 5 E | |
| 71.6 | Should star limits by damage count as the test play shows it, so that the test play is their basis? | The note's later addendum says both now read one number, shield and hull | 5, 8.5 | 70.1 touches it |
| 71.7 | New goals, events and names are called `goal-1`, `event-1`, `counter-1`, in English, whatever the language. Wanted? | English | 5 | `0066` question 5 (W6's decision H) asks the same of groups |
| 71.8 | Goals, events, conditions and actions cannot be moved up or down. Is moving wanted? | Added last; removed | 5 | |
| **73.1** | "Byggda i den egna editorn" (FX_R09.16): the missions were written as files by their builder, in the form the editor saves; each opens in the editor and saves back the same bytes. Does that count, or shall a person build them in the window? | Written as files, and changed as files after the mission review (`0077`) | 8.7 | |
| **73.2** F | The tutorial's first step shows rotation by a target to hit. Right, or shall the mission format get a goal or trigger for the ship's heading? | A target | 2 | |
| 73.3 F | The texts name player 1's shipped keys. With other keys, another seat or a gamepad they are wrong. Shall a text be able to name the keys the player has? | Shipped keys, written out with a reservation: now also in the tutorial's steps and in every briefing where a key matters (`0077`) | 2, 3, 4, 7 | 75.10 |
| **73.4** F | Shall a mission fix its rule set, or the setup offer no choice? Under Klassisk the gates of Slungan and of the tutorial's last step need no moon | **Builder's choice in force, question open:** a mission is flown under Modern, and the setup's rule row shows it and cannot be changed (`0078`) | 2, 3, 8.6 | 76.10, 78.2 |
| 73.5 | A goal's fuel limit and time limit are not on the display. Shall it show what a goal has left? | Not shown | 7 (Snålskjuts) | |
| 73.6 | A ship that cannot lift is not brought back in a mission. Shall it come back at its checkpoint, or is "such a mission has a clock" the rule for builders? | Not brought back. Since `0077` and `0078`: the ground of each body that holds a ship down takes the ship, Slungan's fuel does not run out, and the pause has `Börja om uppdraget`. A dry tank elsewhere still waits for the clock | 3, 4 C, 7, 8.9 | 75.7 answers it for one mission; 77.8 |
| 73.7 F | The missions' texts are in Swedish only. Shall missions carry both languages? | Swedish | 2–7 | |
| 73.8 | Are the star limits fair once flown? Is a tutorial of 72 s for a script the right length for a beginner? | The builder's, from a script | 2, 3 | 75.8 and 76.5 ask it of their missions |
| 73.9 | The display does not wrap a mission's text. Shall it wrap? | One line, at most 125 characters; a longer one is cut with `...` | 2, 5 C | |
| 73.10 | The names: the campaign Stjärnvägen; the levels Övningsfältet, Månporten, Jätten, Budvägen; the bodies Klotet, Järnklotet, Fyrklotet, Månen, Jätten, Stenklotet. (The mission Snålskjuts' level is not the race level Snålskjutsen.) | As listed | 2, 3, 4, 7 | 75.9, 76.11 and 77.14 list the rest |
| **73.11** F | The third step can be made without the brake. Shall it ask for the brake alone? That needs a trigger or goal that sees the equipment used. | With or without | 2 | |
| 74.1 F | Should the setup offer the player's own missions and campaigns, with a choice of campaign? | Not offered. The folder names are settled as a builder's choice: 78.1 | 5 D, 6 | 71.1 |
| 74.2 | With the campaign tool in hand, Undo, Redo and the check's list are the campaign's; saving it is a button of its page. The wanted division, or a window of its own? | As described; the title is the campaign's too (74.11) | 6 | |
| 74.3 | A campaign's file name is made from its name. Should the builder type a file name, as for a level? | From the name | 6 | |
| 74.4 F | A first mission that waits for a later, open one is refused. Wanted, or should the order shown and the order of unlocking be free of each other? | Refused | 6 | |
| 74.5 | A mission removed from a campaign stays named by the missions it opened, until the builder turns the name off. Should removing it take it out? | Stays named, listed as an error | 6 | |
| 74.6 | The key 1 takes the campaign tool, since every letter is taken. Acceptable, or no key? | 1 | 6 | |
| 74.7 F | "Any one of several" opening a mission is not built in the tool either. | All of those named | 6 | 70.2 |
| 74.8 F | "Texter" in FX_R11.19 is read as the campaign's name and description. Are other texts meant, such as one shown when the campaign is finished? | Name and description | 6 | |
| 74.9 | A level made for missions only, with no whole mission in hand, has its start point judged with one ship and the tuning's engine. The right ship? | As described | — (the editor's check) | |
| 74.10 New | "Öppnas av" as boxes or as a list. The boxes are wrapped onto lines, so the page grows with the square of the campaign. Should it be a short text of the missions chosen, with a list to add or take one away? | Boxes, wrapped | 6 | |
| 74.11 New | The window's title is the campaign's while its tool is in hand, and the level's otherwise. Right, or should the title always name both? | The campaign's with the tool in hand | 6 | |
| 74.12 New | The editor's panel is 400 pixels wide in every window. In a window wider than 1280 the canvas takes the room. Should the panel grow too? | 400 pixels | 5, 6 | |
| 75.1 | Bärgning's capsules are sent out, with a jump, when the ship comes to the liner. Right, or shall they fall from the start and be lost after 36 s? | Sent out on arrival, or as soon as a capsule leaves the liner's zone, whichever comes first (`0077`) | 7 (Bärgning) | |
| 75.2 | Bogseringen's wreck is put back when it strikes the planet. Shall a wreck that strikes end the mission? | Put back | 7 (Bogseringen) | |
| 75.3 F | A cargo cannot start with a velocity, so nothing falls in a decaying orbit. Shall cargo get one? | At rest | 7 (Bogseringen, Bärgning) | |
| 75.4 F | A pickup cannot go in orbit; Samlaren's crystals lie still. Shall a pickup be able to follow an orbit? | Still | 7 (Samlaren) | |
| 75.5 F | "Land on a body" is asked as "landed, inside a zone that holds only that body". Shall the goal `nå en plats` take a body? | A zone | 7 (Kometen) | |
| 75.6 F | No trigger sees the tether break, so no text can tell the player. Shall there be one? | None | 4 B, 7 | |
| 75.7 | Samlaren's atmosphere destroys a ship that sinks into the giant, so that it comes back. The right answer to 73.6 for this mission? | Destroyed. An empty ship comes back at the base; one with crystals on board ends the mission (77.6) | 7 (Samlaren) | 73.6 |
| 75.8 | The order of the four missions, and their star limits: do they rise, and are they fair? | The order is now a branch: Bogseringen, Kometen, Bärgning, Samlaren (77.11). The limits are in part 7's table | 7 | 73.8, 76.5, 77.11 |
| 75.9 | The names: the levels Blyklotet, Kristallringen, Härden, Kometbanan; the bodies Blyklotet, Dimjätten, Härden, Glöden, Kometen; the liner Aurora. | As listed. Only one planet is called Blyklotet now (P14) | 7 | 73.10, 76.11 |
| 75.10 | The briefings name Enter as the tether's key for player 1. | Written out | 4 B, 7 | 73.3 |
| 76.1 | Ammunition that runs out: the cannon runs on energy that comes back; the only rounds are bombs. The idea Vakten was not built for it. Shall a weapon that destroys ships take rounds, or a level limit the energy? | Energy comes back | 7 (Rivningen) | |
| 76.2 F | A goal for a loose object brought to a zone; the idea Gruvan was not built for lack of it. Shall `leverera last` count any named object at rest in the zone, or the format get a goal? | Only a cargo let go from the tether | — (not built) | |
| 76.3 | Krökta skott's jamming is zones that forbid fire, laid where the turret sees. Good enough, or shall a turret jam what it sees? | Zones | 4 C | 77.13 touches it |
| 76.4 | A turret's shots destroy another turret. Wanted? | They do. **Builder's choice in force, question open:** Krökta skott's mast was moved so that the turret's fire cannot be drawn through it (`0077`) | 4 C | 77.4 |
| 76.5 | The star limits are a machine's. Shall the limits be set from a person's play, at this playtest? | From the script. Krökta skott's three stars now ask for 43 s, and the script needs 31.9 s | 4, 7 | 73.8, 75.8 |
| 76.6 | The predicted path is 6 s long; Tjuven's glide is about 20 s. Shall a mission be able to ask for a longer path, or is finding it by trying the point? | 6 s | 4 D | |
| 76.7 | Pressure waves go through walls, and Rivningen is built on it. The physics you want, or shall a wall shelter what is behind it? Then Rivningen is built anew. The flight-lab judge asks for your answer before the mission is frozen | Through walls | 7 (Rivningen) | |
| 76.8 | What the guards see is not on the display. Shall it show a guard's sight? | One zone is drawn, a little outside one guard's range | 4 D | |
| 76.9 | The goal `överleva` counts a ship that was lost and has a life left. In Rivningen a ship destroyed by the reactor's wave still won. Right? | **Builder's choice in force, question open:** in Rivningen a ship lost after the reactor has gone now loses the mission, by an event (`0077`). The goal itself counts as before | 7 (Rivningen) | 77.7 |
| 76.10 F | Either rule set: under Klassisk walls kill and there is no predicted path, which makes Tjuven and Krökta skott much harder. | **Builder's choice in force, question open:** Modern only (`0078`) | 8.6 | 73.4, 78.2 |
| 76.11 | The names: the levels Skuggsidan, Depån, Spärren; the planets Svartklotet (it was Blyklotet) and Smygklotet; Tornet, Radarmasten, Vakttornet, Reaktorn, Förrådet, Valvet, Hörhållet. | As listed | 4, 7 | 73.10, 75.9, 77.14 |
| 77.1 New | Shall a shot's recoil be held by the soft cap, or cost something? Within a body's range the cannon is an engine without a limit. | Not held. Three levels forbid fire to keep it out: Snålskjuts', Tjuven's and the tutorial's east of the hall | 2, 4 D, 7 (Snålskjuts) | |
| 77.2 New | Shall a bomb's blast push the ship that let the bomb go above what its engine may give? | It does. Slungan's ship and the tutorial's start without bombs to keep it out | 2, 3 | |
| 77.3 New | Shall a turret be rammable, and shall a wreck's shrapnel hurt what the wreck was flown at? | Both. Krökta skott's turret has a zone round it that takes a ship | 4 C | |
| 77.4 New | Shall a turret's shots hurt its own side's things? | They do. The mast was moved so that it cannot be used | 4 C | 76.4 |
| 77.5 New | Shall a wave hurt turrets? | It does. Rivningen's optional goal is failed by an event when the reactor goes, so that the wave cannot win it | 7 (Rivningen) | |
| 77.6 New | Samlaren: a ship lost with crystals on board loses the mission, an empty one costs a life. Is that the meaning wanted for "utan att sugas in", or one life, or as it was? | As described | 7 (Samlaren) | 75.7 touches it |
| 77.7 New | Rivningen: staying where one bombed from is now the end, and a clean flight needs the afterburner. Is that the mission wanted? | As described | 7 (Rivningen) | 76.9 |
| 77.8 New | Slungan's fuel does not run out, and the afterburner there costs nothing. Shall the afterburner missions have a pad, a tank that fills by itself, or a ship brought back when it is dry? | Slungan: endless fuel. Rivningen and Tjuven: a tank that can run dry | 3, 7, 8.9 | 73.6 |
| 77.9 New | Krökta skott's ship has the brake. Right, or shall every mission of the weapons' branch have the afterburner? | The brake | 4 C | |
| 77.10 New | The clocks are now 2.5 to 4.5 times the scripted runs. Are they long enough by hand? | See part 7's table | 3, 4, 7 | |
| 77.11 New | The campaign branches after Budet. Is that the order wanted? | Two branches: the tether's and the weapons' | 3, 4, 7 | 75.8 |
| 77.12 New | Krökta skott never gives the curved-shot stunt: only a hit on a ship counts, and its shots turn at most 27.7° of the 30° asked. Shall a hit on a turret count, or the angle be less? | No stunt | 4 C | 70.6 touches it |
| 77.13 New | Budet's belts and the locked weapons are told in the briefings and by an outline on the screen. Is that fiction good enough? | As described. How the outlines and zones look has not been looked at by anyone | 2, 4, 7 (Snålskjuts) | 76.3 touches it |
| 77.14 New | The names: Svartklotet; the zones vapenlåset, närförsvaret, strålbältena. | As listed. The zones' names are seen in the editor, not in play | 4 | 73.10, 76.11 |
| 78.1 New | The folder names of the player's own files are Swedish (`banor/`, `uppdrag/`, `kampanjer/`) and the game's own are English (`levels/`, `missions/`, `campaigns/`). That is what keeps them apart. Are the names wanted, or others? | **Builder's choice in force, question open:** as listed. Own missions and campaigns were under `missions/` and `campaigns/` | 5 D, 6 | 74.1 touches it |
| 78.2 New F | A mission is flown under Modern, and the setup shows the rule set without a choice. Is that the rule, or shall a mission say its own rule set? That is a new field and version 2 of the mission format. | **Builder's choice in force, question open:** Modern, shown and fixed | 2, 3, 8.6 | 73.4, 76.10 |
| 78.3 New | `Börja om uppdraget` starts the mission again at once, without a question and without the briefing, and the try that was left is saved as a recording and counted nowhere. Wanted, and is the wording right? The row that leaves a mission still reads `Avbryt matchen`. | As described | 2, 3, 4 | |
| 78.4 New | The results' rows after a won mission are `Nästa uppdrag`, `Flyg igen`, `Till menyn`, with the first selected; `Försök igen` and `Flyg igen` start at once, and `Nästa uppdrag` goes to that mission's briefing. Is the order right, and the words? | As described | 2, 3, 4 B | |
| 78.5 New | The star limits stand beside the setup's rows under the campaign's list, and the results show what the next star asks. They are not on the briefing's board or on the display in play. Is that where they are wanted? | As described | 3 | |
| 78.6 New | A time, a fuel or a damage in the results is rounded up to the precision of the mission's limits, so that a number shown within a limit kept it. The alternative is to round to the nearest and now and then show 37 s beside a star whose limit of 37 s was not kept. Which is wanted? | Rounded up | 3 | |
| 78.7 New | A recording's file begins with `duell-`, `lopp-`, `vagor-` or `uppdrag-`. Are the words right, and shall the mission's name be in the file's name too? | As listed; no mission name | 3 | |

**94 questions:** 6 of `0067`, 1 of `0068`, 14 of `0070`, 8 of `0071`, none of `0072`, 11 of `0073`, 12 of `0074`, 10 of `0075`, 11 of `0076`, 14 of `0077`, 7 of `0078`. That is the 63 of the first protocol and 31 new: 67.6, 70.9–70.14, 74.10–74.12, all of `0077` and all of `0078`. (73.11 was in the first protocol already.)

**Asking the same thing:** 70.2 and 74.7; 71.1 and 74.1; 73.3 and 75.10; 73.4, 76.10 and 78.2; 76.4 and 77.4. **Touching each other:** 73.6, 75.7 and 77.8; 76.9 and 77.7; 75.8 and 77.11; 70.6 and 77.12.

**A builder's choice is in force for:** 70.10, 73.4 with 76.10 and 78.2, 76.4, 76.9 and 78.1. Each is still yours to answer.

**From the flight-lab judge** (`docs/waves/W7/flyglabb-vajer.md` and `flyglabb.md`), not from a decision note: whether the heavy pick-up with the afterburner is fair (B3; part 8.2); whether the springy rope feels right (N6; T11); whether towing in a duel is fun, and a ship rammed by its own cargo fair (N7, N9; part 8.3).

---

*If you are playing, you need read no further, except the form in section 14 and the signature in section 15. No answer is written in below. The answers are yours, and are written in word for word only once you have given them.*

## 11. Traceability: the requirements, and the step that lets a person judge each

The status is as in `docs/krav/krav.yaml` at `0559eb2`: of W7's 80 requirements, 72 are `klar` (62 Ska, 10 Bör) and 8 `pågår` (all Ska). At `b99de43` it was 64 and 16. The plan's gate criterion 2 asks that every Ska requirement of the wave is `klar`.

- No W7 requirement has a `manuell:` line, so no answer here closes a requirement by itself (P9).
- The plan's gate criterion 4 asks for the human check, signed, "med en rad per krav som vilar på den".

**In progress.**

| Requirement | Why it is in progress | The step that lets a person judge it | What your answer can do |
|---|---|---|---|
| FX_R02.16 the tutorial teaches six things, one at a time | Whether it teaches is for a person (`krav-oberoende-a.md`, D1 a); rotation, the brake and the rule set are questions | **Part 2, Q1 and Q2**; T1–T3, T28; 73.2, 73.4, 73.11 | **Decides the check.** With Q1 "yes, without help", Q2 "yes" and your signature it can be set to `klar`, once it has a `manuell:` line (P9) |
| FX_R09.16 a tutorial and ten missions, built in the editor | 73.1; whether the missions are fun, fair and of the right difficulty is this playtest's (`0077`); the mission critic's round 2 is not in yet | Parts 2–4 and 7; part 8.7 | 73.1 decides the reading. Q4–Q6 inform it |
| FX_R10.01 a mission's parts, "lagrat i banfilen" | 67.1 | Part 5 D: two files are saved | 67.1 decides it |
| FX_R10.09 checkpoints save the mission's state, and a ship goes on from there | 67.2 | Part 2: a ship lost in step 5 or 6. Part 5 F | 67.2 decides it |
| FX_R07.13 objects a mode or mission needs are put back | 68.1; flags and balls come in W8 | Part 4 B; part 7, Kometen; part 8.1 | 68.1 decides the mission half |
| FX_R09.01.03 the mode Mission, later for 2–4 | 2–4 players come with FX_R09.12, in W8 | Parts 2–4: one player | Nothing; it waits for W8 |
| FX_R10.04, FX_R10.04.32 events; "spela ett ljud eller byt musik" | The music is W9's | Part 5 C 3, the optional sound | Impression of the sound half |

**Set to `klar` since the first protocol, on tests added after the audits.** FX_R10.04.08, FX_R10.04.10, FX_R10.04.11, FX_R10.04.14 and FX_R10.05 (counters, flags and timers read by name; the player lands or is destroyed), FX_R10.12 (names follow a rename), FX_R11.16 and FX_R11.21 (the test play's numbers and panel). A person's look at part 5 E and part 8.4 no longer stands in for a missing test; it tells the builder whether the window shows what the tests assert.

**Done on tests, but resting in part on what only a person can judge.** The second requirements audit lists them for the gate report (`krav-runda-2.md`, section 7); each decision note says so under "Not shown by a test".

| Requirement | What no test shows | Part; check |
|---|---|---|
| FX_R01.11, FX_R10.14, FX_R11.11 missions built in forms, without programming | A person building one in the window, finding and working the forms. **The second half of the plan's check** | **Part 5, Q3**; T12 |
| FX_R01.09 played alone, against computer ships and in missions | That the game can be played so in the window: the tests go through the game's logic | Parts 2–4 |
| FX_R10.07 the board, typed with sound | How the click sounds; whether 40 characters a second reads well | Parts 2, 3; T1, T4, T5 |
| FX_R10.08, FX_R16.08 goals on screen, in the world and on the radar; the map | That the marks and the map are seen and understood: the shapes are placed, not looked at | Parts 2–4; part 5 E; T8, T28 |
| FX_R10.10, FX_R13.06 stars; FX_R10.11 the campaign and its locks | Whether the limits are fair; whether the campaign, the stars and the limits can be read | Part 3; T6, T7 |
| FX_R13.05 aerobatics | "Synligt erkännande": that a stunt is seen in the heat of a match, and feels earned | Parts 2–4; part 8.8; T9, T25 |
| FX_R04.24, FX_R06.04.08, FX_R07.03.12 the tether and cargo | How a cargo swings and drags, and breaks, to the hand and the eye; the tether's colours | Part 4 B; parts 5, 7, 8; T10, T11 |
| FX_R07.03.06, FX_R10.04.24 doors | How a door reads to a player. No shipped level has one (P5) | Part 5 E; T15 |
| FX_R11.16, FX_R11.21, FX_R11.28 the test play's numbers, its panel, a test play from a checkpoint | That the panel can be read during a test play, and the checkpoint's button found; whether it starts where a builder expects (71.3, 71.4) | Part 5 E, F; T13, T14, T16 |
| FX_R11.19 campaigns put together in the editor | Putting a campaign together with a mouse | Part 6; T17 |
| FX_R08.13 events that move the camera | How the move looks. No shipped mission moves the camera (P5) | Part 8.11 |
| FX_R10.06, FX_R10.04.25–.27, .30, .31 events that change gravity, set off waves and start timers | A player never meets them: no shipped mission uses them (P5) | Not covered. Build them in part 5 if you wish |

**Which requirements should point at the gate report with a `manuell:` line** (`krav-runda-2.md`, section 7; P9): FX_R02.16, which cannot become `klar` without the check; FX_R01.11, whose own sentence is the plan's second check; and FX_R09.16, once you have answered 73.1. That is the builder's to do, after your answer.

**How the answers are read.**
- Questions 1–3 need what they ask for: the minutes, the step, "without help". A general "yes" or "fine" does not answer them.
- A "yes" to a decision you did not try yourself is written as given "without your own check" (`docs/adr/0009`).
- A builder's choice that is in force is not turned into your answer by your saying nothing.
- **Where the answers go:** W7's gate report (`docs/waves/W7/grindrapport.md`, written at the gate), under "Beställarens svar", as `docs/adr/0009` says: the question and the answer, word for word; the date, and where the answer was given; nothing beyond what the answer covers. You are told that your answer is written in, and where.
- **After the playtest,** the playtest leader reads your answers, the log and the recordings, and writes `docs/waves/W7/spelprov-resultat.md`.

## 12. What the builder cannot verify, and only play can tell

- **Sound.** Whether the typing click is pleasant at the briefing, in play and in the summary. Which silent things need a sound (P12). Nothing has been heard by anyone who built or reviewed W7.
- **Feel.** How the tether hooks, pulls, swings and breaks in the hand. Whether a landing on the comet can be flown by a person. Whether the brake and the afterburner on one key, differing by mission, confuses, now that each briefing says which it is.
- **Fun.** Whether any of the ten missions is fun, and whether the idea of each comes across: the sling, the fall past the giant, the orbit through the ring, the chain of blasts, the glide.
- **Doable.** Every mission is won by a script that holds only player 1's keys. The script's timing and aim are a machine's. In Krökta skott the aim is 0.65° wide by the critic's measurement; in Tjuven the glide about 3°. Whether a person finds either is not known. The critic's figures are from round 1, before the missions were changed.
- **Fair.** Whether the star limits, set from the script's runs with a quarter to spare, can be reached. Whether the shorter clocks give a person time enough. Whether each branch rises: the order is the critic's estimate, made without playing.
- **Teaching.** Whether a beginner learns the six things from the tutorial, makes its fifth step with the new hint, and keeps what was learnt in Slungan.
- **How it looks on your screen.** The texts are measured by the font's numbers to fit the window at 1280 × 720 and at 1024 × 640, at the standard text size; nobody has looked. New since the image review, and seen by no reviewer whose report I could read: the campaign beside the rows with the star limits under it; the results' rows and next-star line; the campaign page with its boxes wrapped; an outline round each level whose weapons are locked; the ember-coloured zones round Krökta skott's turret, on three planets' grounds and north and south of Budet's planet. The image review in `docs/waves/W7/` is of `b99de43`, and rejected two images that have been rebuilt since.
- **Gamepads.** A gamepad has no button for the tether (`0068`), so the cargo missions cannot be flown with one. Whether it has one for the map is not checked. The texts name keyboard keys only (73.3).
- **The keyboard.** Whether `-` is the key marked so on your keyboard (P20), and whether F5–F8 need fn.
- **The build that is played.** You play after W9. W8 plans missions for 2–4 players and more ship classes; W9 plans music, more sound and the look. This protocol cannot know what they changed (P17).

The author of this protocol has read the code, the data and the documents. They have not started the program, seen the screen or heard anything.

## 13. For the builder: what was checked, and findings

**Scope.** Checked 2026-12-04 against commit `0559eb2` (the tip of `w7`), in a worktree of its own; first written 2026-12-03 against `b99de43`.
- **Run:** only `git`, and short Python scripts that read the mission, level, campaign, tuning and editor-default files, the tester's progress file and `krav.yaml`.
- **Not run:** no Gradle task, no test, no game window. Nothing seen or heard. Every test named below was read, not run.
- **Changed:** nothing but this file. Nothing was committed.

**What changed in the protocol.**
- **The plan:** the core now flies Slungan as a player meets it, then Budet, Krökta skott and Tjuven from the menu with the tester's file. Kometen as a test play is gone.
- **Keys that would have gone wrong:** stopping the tutorial is Esc, Down twice, Enter (once is `Börja om uppdraget`); from the row `Uppdrag` to `Starta` is Down three times (`Regler` is passed by); Enter on a won mission's results goes to the next briefing; the log command has `tee -a`, since the game is started twice.
- **Folders and words:** `uppdrag/`, `kampanjer/`, `uppdrag-….replay`, the title and status lines of the editor, the checkpoint's button.
- **Every mission fact:** from the files at `0559eb2` and `0077`'s table. No number was carried over unchecked; the ones taken from a note and not from a file are marked with the note.
- **Questions:** 31 new decisions; the reviewers' questions tied to steps; T23–T32; a marked place for the mission critic's round 2.

**Read.**
- **Plan and requirements:** the plan's W7 section; every W7 requirement's status in `krav.yaml`.
- **ADRs:** `0077` and `0078` in full; the addenda of 2026-12-03 and 2026-12-04 of `0067`, `0068`, `0070`, `0071`, `0073`–`0076`, and every list of questions in them.
- **Reports:** `banor.md`, `telemetri.md` (its verdict and questions), `bilder-grind.md` (its notes and "What a person must check in play"), `flyglabb.md`, `krav-runda-2.md` (section 7), `arkitektur-runda-2.md` (round 1's state, the findings, what should not be frozen).
- **Data:** the eleven mission files, their levels, `campaigns/stjarnvagen.json`, `data/settings.json`, `data/tuning.json`, `data/editor/defaults.json`, `data/editor/mission.json`, `data/rules/*.json`, `text/sv.json`, `tools/playtest/framsteg-alla-oppna.json`.
- **Code:** as in the table below. Files that `git diff b99de43..0559eb2` does not touch (`MissionEditor`, `MissionFields`, `InputMapper`, `EditorScreen`'s key handling, `Replay`) were taken as checked the first time.

| Claim in the protocol | Where (read, not run) |
|---|---|
| The main menu's six rows | `GameFlow.java` 1082–1090 |
| The modes' order; Left once from `Duell` gives `Uppdrag`; the 21 rows; which rows can be chosen in the mode Mission; the rule row fixed | `DuelSetup.java` 55–61, 259–261, 349–357, 457–560, 575–600; `MenuList.java` 37–44 |
| A locked mission's row and start row; the campaign beside the rows; what a locked line names; the star limits' lines | `GameFlow.java` 505–510, 809–839, 848–886, 904–921; `Progress.java` 98–110; `CampaignList.java`; `Stars.java` 84–96 |
| A mission is flown under Modern | `GameData.java` 439–446; `data/rules/modern.json` and `klassisk.json` (`standardFor` names no mission); `MissionMenusTest` 79 |
| The briefing's screen; Enter starts at once; Esc goes back to the setup; the setup shows the chosen mission's briefing, locked or not | `GameFlow.java` 516–520, 528, 601, 1306–1313, 1335–1339 |
| The pause's three rows in a mission; `Börja om uppdraget` starts a fresh match and keeps the left try's recording | `GameFlow.java` 529–546, 1092–1100; `MissionMenusTest` 262 |
| The results' rows after a win and after a loss; `Nästa uppdrag` goes to the briefing; the 1.5 s | `GameFlow.java` 112, 548–566, 1044–1078, 1101–1108; `MissionMenusTest` 392, 417, 487 |
| The results' lines; the measures rounded up; the next star's line | `GameFlow.java` 1556–1659; `Stars.java` 107–110 |
| Player 1's keys | `assets/data/settings.json` 6–18 |
| A recording's file name and log line; nothing plays one back for a person | `FlightFiles.java` 66–104; `MatchFilesTest` 50; a search of `*/src/main` for callers of `DuelRecording.play` finds none |
| The game's folder; the progress file's name; read when the game starts; a broken file set aside | `HomeDirectory.java` 30–32; `Game.java` 79; `Progress.java` 23, 36–52 |
| The tester's file names exactly the campaign's missions, for the player without a profile, and every mission then starts | `tools/playtest/framsteg-alla-oppna.json`; `SetupFitTest.java` 262–306 |
| The window's size and its smallest | `DesktopLauncher.java` 29–32; `ScreenLayout.java` 16–29 |
| The display's mission lines; fuel in whole numbers | `GameView.java` 779–797, 855–864; `sv.json` |
| The editor's tool keys and help line; Esc puts a tool away before it leaves | `EditorModel.java` 91, 542–552; `sv.json` 314; `EditorScreen.java` 223–237 |
| The file list's order and words; the folders; `Spara som egen`; the status lines; the title | `EditorModel.java` 227–238, 1112–1126, 1162–1240, 1315–1375; `GameFlow.java` 1378–1390; `sv.json` |
| What a new level, mission, goal, event, action, text and counter start as | `data/editor/defaults.json`, `data/editor/mission.json`; the forms' labels and choices in `sv.json` 678–776, 887–947, 956–1008 |
| The panel's lines; F6, F7, F8 | `TestPanel.java` 150–250; `sv.json` (`testPlay.*`) |
| A test play ends 2 s after the mission; Esc ends it | `GameMatch.java` 39, 515; `GameFlow.java` 318–332 |
| The checkpoint's button says its time; the checkpoint goes when a file is opened or a new level made; a checkpoint after an event by hand | `MissionRows.java` 241–269; `EditorModel.java` 1245–1267; `CheckpointPlayTest.java` 289, 328, 368, 393 |
| The campaign page's rows, its files, saving, the title | `CampaignTool.java` 91–104, 137–213, 285–293, 310–425; `EditorCampaignTest.java` 237 (`Fel: campaign: …`) |
| Each mission's briefing, texts, goals, clock, lives, equipment and stars; each level's bodies, zones, fuel and edge; the campaign's order | `assets/missions/*.json`, `assets/levels/*.json`, `assets/campaigns/stjarnvagen.json`, read by script |
| The scripted runs; when Slungan's moon passes the gate; what each change to a mission was for | `0077`. The builder's numbers; not run or worked out by me |
| The critic's and the judge's measurements | `banor.md`, `flyglabb.md`. Theirs, at `b99de43` and `eead394`; not run by me |

**Assumed.**
- That `tee -a` passes the game's log through, as W4–W6 assumed of `tee`.
- That libGDX names keys by their place on an American keyboard (W4's F4). It bears on P20.
- That Java's `%.0f` rounds a half up, so that 97.5 units of fuel show as 98, as Snålskjuts' texts need.
- That the map's key works in a test play as it does in a match.
- That the tutorial's briefing takes 11 s: 446 characters at 40 a second, spaces counted.

**Not checked.**
- Anything in the window: layout, sizes, whether the side panel scrolls, how long anything takes, how the new zones and outlines are drawn.
- The slow tests and the chaos runs' counts.
- Whether an own level with the modes `duell` and `uppdrag`, as part 5 saves it, is offered by the setup without a notice.
- What `Bränsle` shows in Slungan, where the fuel does not run out.
- `en.json`, beyond five rows.

No obstacles (*Hinder*). No defect (*Brist*) is left: P1 was the one, and it is closed. The rest are notes (*Notering*). They are numbered P so as not to be taken for the keys F5–F8. P18–P22 are new.

**The state of P1–P17.** Closed: P1, P2, P4, P6, P7, P8, P11, P13, P14, P16. Closed but for one part: P10. Open: P3, P5, P9, P12, P15, P17.

| No. | Severity | State | What, and where it was checked | What remains, and proposal |
|---|---|---|---|---|
| P1 | Brist | **Closed** | The tutorial's briefing now says `nedåtpil vänder nosen bakåt, mot färden`, and step 3 `vänd nosen bakåt med nedåtpil` (`assets/missions/ovningen.json`) | The settings' row still reads `Vänd mot färden` (`sv.json`, `action.retro`; W3's word). T2 asks whether a beginner reads it right |
| P2 | Notering | **Closed, by a file outside the game** | `tools/playtest/framsteg-alla-oppna.json`, held to the campaign by `SetupFitTest.withTheTestersProgressFileEveryShippedMissionStartsAndItsBriefingIsOnTheBoardWhole`. Part 4 A uses it | The game itself has no way round the locks. The file replaces the tester's own progress, and counts for the player without a profile only (P21) |
| P3 | Notering | Open | A person cannot watch a recording: `DuelRecording.play` has no caller in `*/src/main` | And a recording plays back only in the build that made it (`arkitektur-runda-2.md`, N6): the customer's files from this playtest can be played back in the played commit only. Proposal as before: play them back in a test after the playtest, in that build, and report |
| P4 | Notering | **Closed** | Files are named `duell-`, `lopp-`, `vagor-`, `uppdrag-`, and the log says `Uppdraget sparat i …` (`FlightFiles.java` 66–104; `MatchFilesTest`) | 78.7 asks whether the mission's name should be in the file's name |
| P5 | Notering | Open | No shipped level has a door (script: 23 levels, none). The shipped missions use the actions `text`, `move`, `showGoal`, `flag`, `end`, `checkpoint`, `counter` and `setGoal`, and no timer. Only the tutorial saves a checkpoint | As before: a player of the shipped game never meets a door, a camera move, a sound, a timer or a change of gravity set off by an event. Parts 5 and 8.11 have the customer build some. Proposal: one campaign mission with a door and a camera move |
| P6 | Notering | **Closed** | The limits stand under the campaign's list in the setup, for a locked mission too, and the results say what the next star asks; the measures have the limits' decimals (`GameFlow.java` 904–921, 1603–1622; `StarLimitsTest`) | Not on the briefing's board or in play: 78.5. Rounded up: 78.6 |
| P7 | Notering | **Closed** | Rivningen's briefing and two of its texts name the bomb's key; the tutorial, Slungan, Snålskjuts, Tjuven and Kometen name N for the map; each briefing says what the comma key is in that mission (the mission files) | The texts name the shipped keys only (73.3). Whether "minus" is the right word for the bomb's key on the customer's keyboard: P20 |
| P8 | Notering | **Closed** | After a loss `Försök igen`, `Till menyn`; after a win a row `Nästa uppdrag` for each mission it opened, `Flyg igen`, `Till menyn` (`GameFlow.java` 1044–1078; `MissionMenusTest`) | The first row after a win is now `Nästa uppdrag`: P19 |
| P9 | Notering | Open | Still no W7 requirement with a `manuell:` line (script over `krav.yaml`: none of the 80) | `krav-runda-2.md`, section 7, proposes the same three as section 11 here: FX_R02.16, FX_R01.11, FX_R09.16 |
| P10 | Notering | **Closed but for one report** | `banor.md`, `telemetri.md`, `bilder-grind.md`, `flyglabb.md`, `krav-runda-2.md` and `arkitektur-runda-2.md` are there, and their questions are tied to steps in section 9 | The mission critic's round 2 is not in `docs/waves/W7/` at `0559eb2`; a marked place waits in section 9. No image review of the rebuilt images is there either (section 12) |
| P11 | Notering | **Closed** | The button's label is `Provspela från kontrollpunkten … s in` (`MissionRows.java` 253–268; `CheckpointPlayTest.theButtonItselfSaysHowFarInTheCheckpointWasSaved`) | T16 asks whether it is where a builder looks |
| P12 | Notering | Open | `assets/sounds/` and `AudioDirector.java` are unchanged since `b99de43`: the typing click is still W7's one sound | T15 and T18 ask which are missed |
| P13 | Notering | **Closed** | `EditorModel.opened()` lets the checkpoint go (1245–1267); `CheckpointPlayTest.theCheckpointOfOneMissionIsNotOfferedForAnotherOneOpenedOrANewOneMade` | Part 5 F is therefore done before G |
| P14 | Notering | **Closed** | Krökta skott's planet is Svartklotet in the mission and the level; Blyklotet is named in Bogseringen's files only | 77.14 asks about the name |
| P15 | Notering | Open | The Waves' `Fiender` and a mission's `Svårighetsgrad` are still one choice (`DuelSetup.java` 70–90, 597–599) | A customer who set the Waves to `svåra` flies the missions at `svår`. Parts 2 and 3 say to leave the row at `medel` |
| P16 | Notering | **Closed** | `CheckpointPlayTest.aTestPlayStartsFromACheckpointReachedAfterAnEventWasSetOffByHand`; the play from the checkpoint now lists the event as `(för hand)` (`0071`, addendum) | None |
| P17 | Notering | Open, by its nature | The first page says which commit this was checked against, and that W8 and W9 change the build | Before the customer plays: check every key, count and word here against that build, and say in the gate report which build was played |
| P18 | Notering | New | In a mission's pause the middle row, `Börja om uppdraget`, starts the mission again at once and without a question. In the tutorial that throws away every step done: the checkpoints belong to the try that was left (`GameFlow.java` 529–541) | On the wave's human check a beginner who opens the pause and presses Down, Enter is back at step 1. The first protocol's way to stop the tutorial (Esc, Down, Enter) would have done exactly that. 78.3 asks. Proposal: ask before starting again, or put the row last |
| P19 | Notering | New | After a won mission the selected row is `Nästa uppdrag`, so Enter goes to the next briefing, and a second Enter starts that mission (`GameFlow.java` 548–566) | A beginner who presses Enter twice after the tutorial is flying Slungan. Part 2 tells the observer to take the keyboard. 78.4 asks about the order |
| P20 | Notering; a Brist if it proves so | New, not verified | Rivningen's briefing and two texts call the bomb's key "minus (-)". The shipped key is `-` as libGDX names it (`settings.json`, `SECONDARY`). If keys are named by their place on an American keyboard (assumed since W4, never confirmed by anyone), that key is the one marked `+`, right of 0, on a Swedish keyboard, and the key marked `-` does nothing | Rivningen cannot be won without the bomb. Full stop and comma sit in the same places on both keyboards, so those words hold either way. Proposal: the customer presses both keys in Rivningen, or looks at `Andra vapnet` in the settings, and says which it is; if it is `+`, the texts need other words, or 73.3's placeholder |
| P21 | Notering | New | The tester's progress file holds wins for the player without a profile only; the test asserts it. With a profile on `Spelare 1` every mission but Övningen is locked again | Parts 1 and 4 A say so. Proposal: a line beside the file that says it, since the file has no comment of its own |
| P22 | Notering | New | Numbers with decimals are written with a dot in the Swedish interface (`bränsle 3.5`, `tid 1.3 s`, `12.3 s in`, `Tid 0.0 s`; `Texts.number`), while Snålskjuts' goal text, written by hand, says `2,5` | Small. More of it is on screen now that star limits and measures have decimals. Proposal: one way of writing them |

**Found in the game's texts and keys, and not a finding of its own.**
- Samlaren's briefing still says that a ship that stops at the ring "sjunker ner i atmosfären och blir kvar". It no longer stays: the atmosphere takes it, and the same briefing says so further on.
- Kometen's text for a lost ship (`> Kometen går fortare än en landning tål. …`) and Rivningen's (`> Skeppet gick förlorat. Kom norrifrån …`) are shown whatever destroyed the ship; the critic noted the first in round 1.
- The row that leaves a mission still reads `Avbryt matchen`, beside `Börja om uppdraget` (78.3 asks).
- Slungan's moon first passes the gate about 45 s in, by `0077`; I did not work that out from the level. If it is so, the first forty seconds of the first mission after the tutorial are a wait, and the third star needs that first pass. Question 4 and 77.10 ask.

## 14. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W7/spelprov-anteckningar.md`.

```
Date:              Build (commit):              Computer, screen, window size:
Beginner: (who; flown anything like it before?)

Part 2:  briefing read to the end: …
  step 1 at …   step 2 at …   step 3 at … (stopped with: …)   step 4 at …   step 5 at …   step 6 at …
  results at …   stars …   ships lost …   opened the pause: …   help given: …
1:
2:
3:
4:
5:  Budet:
    Krökta skott:
    Tjuven:
6:
7:
T1:      T2:      T3:      T4:      T5:      T6:
T7:      T8:      T9:      T10:     T11:     T12:
T13:     T14:     T15:     T16:     T17:     T18:
T19:     T20:     T21:     T22:     T23:     T24:
T25:     T26:     T27:     T28:     T29:     T30:
T31:     T32:
The bomb's key on my keyboard is the one marked:
Missions flown (parts 3, 4 and 7), one line each: mission, tries, won, stars, understood, doable, limits, clock, lives lost, fun, hardest:

Decisions (the number, then the answer; leave out what you do not want to answer):
  67.1:    67.2:    68.1:    73.1:    73.2:    73.4 (76.10, 78.2):    73.11:
  others:
Anything else:
```

## 15. Signature

This is the human check for W7 in `docs/genomforandeplan.md`: *En nybörjare klarar övningsuppdraget utan hjälp. Bygg ett eget uppdrag med tre mål och två händelser.*

**Not signed.** Nothing in this protocol is approved.

```
Answered and signed by the customer: ______________________________

Date: ______________     Answers given in: (the chat / spelprov-anteckningar.md)
```

Only you sign. The gate report (`/vaggrind W7`) has the same line. If you answer in the chat, the builder copies your words into both places, as `docs/adr/0009` says, and tells you where.
