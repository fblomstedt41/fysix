# Playtest W7: missions, the tutorial and the mission editor

You need **a second person for about 20 minutes**: a beginner, for part 2. The rest you do alone. The core takes about 75 minutes and is all the gate needs from you. With parts 6 and one more mission it is an hour and a half. Flying all ten missions takes about an hour more and is optional.

**All of it is optional.** The build goes on either way (`docs/adr/0037`). Anything you do not answer stays unconfirmed until you do. Answer in the chat whenever you like, for example "1: yes, 11 min, 2: yes, 3: yes with the recipe". Or write in `docs/waves/W7/spelprov-anteckningar.md`. A form to copy is in section 14, and the signature line is in section 15.

Written 2026-12-03 for commit `b99de43` on branch `w7`. You will play after W9. So first ask the builder to check the key presses and on-screen words below against that build, and to say what W8 and W9 changed in missions (P17).

| Part | Time | Who | |
|---|---|---|---|
| 1 Start | 3 min | you | |
| 2 **The core:** a beginner flies the tutorial, Övningen | 20 min | a beginner; you watch | **decides the gate** |
| 3 **The core:** an easy mission, Slungan, as a player meets it | 10 min | you | informs |
| 4 **The core:** a hard mission, Kometen | 12 min | you | informs |
| 5 **The core:** build a mission in the editor | 25 min | you | **decides the gate** |
| 6 A campaign of two missions | 8 min | you | optional |
| 7 The other eight missions | about 7 min each | you | optional |
| 8 Extras | 15 min | you | optional |
| 9 Questions | 5 min | | |

**Short version (50 min).** Do parts 1, 2 and 5, then answer questions 1–3. That answers the plan's check. Parts 3 and 4 add the two missions the builders most need a person for.

**An hour and a half:** parts 1–6 and 9, and one mission of part 7 (Budet is the shortest way to see cargo break and come back).

This protocol does not depend on those of W4, W5 and W6.

## Decided in advance

- **Questions 1, 2 and 3 decide the check, and nothing else does.** They are the plan's human check for W7 (`docs/genomforandeplan.md`, "W7 Uppdrag och övning"), word for word: *"En nybörjare klarar övningsuppdraget utan hjälp. Bygg ett eget uppdrag med tre mål och två händelser."*
- **The check is passed if all four of these hold:**
  1. **A beginner flew.** Someone who, before sitting down, has not flown Fysix 2 or its flight lab, has not watched it being flown, and has not read this protocol or the missions' texts. Not you: you have flown since W1. Not the builder. They must read Swedish, since the tutorial's texts are Swedish only.
  2. **They completed it.** The results screen says `Övningen: uppdraget klart`.
  3. **Without help.** Nothing was said or shown to them beyond what "What the beginner may be told" in part 2 allows, and they got there within 20 minutes of the briefing appearing.
  4. **You built a mission.** It has at least three goals and two events. It was saved (`Sparad som … med uppdraget …`), opened again, and test played with at least one event in the panel's list. You may follow the recipe in part 5: the plan does not say "without help" for this half.
- **Why 20 minutes.** The plan sets no time. The tutorial cannot be lost (99 lives, no clock), so without a limit "completed" would always be yes in the end. The builder's scripted run takes 73 s, and the tutorial's two-star limit is 300 s. Twenty minutes is four times that limit. If you want another limit, say so before the beginner starts. A limit changed afterwards does not count.
- **No beginner at hand:** fly the tutorial yourself, so that Slungan opens and you can answer the checks T1–T3. Question 1 then stays unanswered, and the check is not passed yet.
- **What a "no" means:**
  - **The beginner got stuck or was helped:** the step where it happened becomes a fix: a text, a distance, a limit, or a key shown on screen. A new beginner then flies it on a later build. The first one has seen it and no longer counts.
  - **The beginner needed more than 20 minutes:** the slowest steps become fixes in the same way.
  - **You could not finish the mission in part 5:** each place you got stuck becomes a fix in the editor. You try again on a later build.
- **The rest does not decide the check.** Questions 4–7, the checks T1–T22 and the 63 decisions in section 10 become fixes, values to try or proposed changes to requirements.
  - Seven decisions bear on requirements that are still in progress: 67.1, 67.2, 68.1, 73.1, 73.2, 73.4 and 73.11 (section 11).
  - Some would change a file format that W7's gate freezes. They are marked **F** in section 10.
- **No answer stops the build.** The W7 gate is passed only when you have answered questions 1–3 and signed section 15.

## What to note while you play

- **In part 2:** the clock time when each `Steg n av 6` appears, each ship lost, each place the beginner hesitated, and what they said. A table to fill in is in part 2.
- **For each mission:** how many tries, whether you won, the results' line `Stjärnor …   tid … s, bränsle …, skada …`, and what was hardest.
- **In part 5:** each place you had to look at the recipe twice, and each place the editor did something other than the recipe says.
- **Anything that froze, stuttered, was cut off or looked wrong:** where, and what you had just done.

The log goes to `flygningar/spelprov-w7.log`. Every mission started from the menu is saved in `flygningar/` as a recording. Test plays from the editor are not saved.

**The screen text is in Swedish.** Below, what you see on screen is written `like this`. Distances are in the game's unit e, speeds in e/s. A fighter is 12 e long.

| On screen | Means |
|---|---|
| `Spela`, `Editor`, `Inställningar` | Play, Editor, Settings (first, third and fourth rows of the main menu) |
| `Läge`: `Duell`, `Lopp`, `Lopp, först i mål`, `Vågor`, `Uppdrag` | mode: duel, race, race first to the finish, Waves, mission |
| `Uppdrag`, `Regler`, `Svårighetsgrad` (`lätt`, `medel`, `svår`), `Starta` | the mission's row, rules, level of difficulty (easy, medium, hard), start |
| `Slungan (låst)`; `Starta`: `låst` | the mission is locked, and cannot be started |
| `Kampanjen Stjärnvägen`; `2. Slungan  låst: vinn först Övningen` | the campaign's list under the briefing; locked: first win Övningen |
| `Slungan  **·`; `*` and `·` | the best stars a win has earned: a star earned, a star not earned |
| `Genomgång: Slungan`, `Starta uppdraget` | the briefing's screen, and its one row: start the mission |
| `Liv 3   Tid kvar 240 s`; `Liv 99` | lives and the time left; lives, in a mission without a clock |
| `> …` | the mission's latest text, typed out |
| `[ ] …`; `( ) … (valfritt)`; `[x] …: klart`; `[!] …: misslyckades` | a required goal; an optional goal; a goal reached; a goal failed |
| `… (2/6)` | how far a counted goal has come |
| `Slunga! +100`, `Nära passage`, `Fullt varv`, `Krökt skott`, `Landning på rörlig kropp`; `Flygkonst 300 p` | a stunt just flown: a sling, a near pass, a full lap, a curved shot, a landing on a moving body; the sum of aerobatics points |
| `Slungan: uppdraget klart`; `Slungan: uppdraget misslyckades` | the results: won; lost |
| `Stjärnor **·   tid 63 s, bränsle 12, skada 30` | stars, and the time, fuel and damage they were judged by |
| `Till menyn`; `Nästa match` | to the menu; after a lost mission, fly it again (P8) |
| `Paus`: `Fortsätt`, `Avbryt matchen` | pause: continue, stop the mission |
| `Broms`, `Efterbrännare` | the ship's equipment on the display: brake, afterburner |

## 1. Start (3 min)

1. Make sure the screen is awake and the sound is on.
2. In the folder `fysix2`, run:

   ```
   mkdir -p flygningar && ./gradlew run 2>&1 | tee flygningar/spelprov-w7.log
   ```

3. In the menus, Up and Down choose a row, Enter picks it, and Esc goes back. Left and Right change a row's value. Up from the top row goes to the bottom row. Rows that cannot be chosen are skipped.
4. A mission is flown by the first seat that plays, `Spelare 1`, with player 1's keys. Check that the row `Spelare 1` in the setup says `människa`, or your profile. Wins and stars are kept per profile, and for the player without one.

| Player 1 | Key | In the settings (`Inställningar`, `Styrning, spelare 1`) |
|---|---|---|
| Turn | Left and Right arrows | `Sväng vänster`, `Sväng höger` |
| Thrust | Up arrow | `Gas` |
| Turn the nose against your motion | Down arrow | `Vänd mot färden` |
| Fire the cannon | full stop | `Skjut` |
| Brake or afterburner, whichever the mission gives the ship | comma | `Förmåga` |
| Drop a bomb (only Rivningen has bombs) | `-` (if not, see W5's protocol, part 1) | `Andra vapnet` |
| **Tether:** hook the nearest cargo; press again to let go | Enter | `Vajer` |
| **Map:** shown while held | N | `Karta` |
| Zoom all the way out while held | M | `Zooma ut helt` |
| Pause | Esc | |

If your settings file or profile is older than W7, the game gives it the shipped keys for `Vajer` and `Karta` where they are free. If Enter or N does nothing, look there first.

## 2. The core: a beginner flies Övningen (20 min)

**This part decides** the first half of the plan's check: questions 1 and 2.

**Setting up, before the beginner sits down.**
1. In the main menu, `Spela` is the top row: press Enter.
2. At `Läge`, press Left once (from `Duell`), or Left or Right until it says `Uppdrag`. The screen's title becomes `Uppdrag`, and the second row, `Uppdrag`, says `Övningen`.
3. Leave `Regler` at `Modern` and `Svårighetsgrad` at `medel`.
4. Press Up once. The cursor goes to `Starta`, the last row. Do not press Enter.

**What the beginner may be told.** Say this, and nothing more:

> *"Det här är ett flygspel. Följ det som står på skärmen. Enter går vidare. Jag svarar inte på frågor medan du spelar, men säg gärna högt vad du tänker."*

- **Allowed:** that sentence; "what does the screen say?" as the answer to any question; starting the clock.
- **Not allowed:** naming or pointing at a key; saying what a step means or where something is; taking the keyboard; nodding or wincing at a try. If any of this happens, note the step. The check is then not passed "without help".
- **You may stop it** after 20 minutes: Esc, Down, Enter (`Avbryt matchen`).

**What happens.** I read this in the mission's files and the code; I have not seen it.
- Enter on `Starta` shows the briefing, `Genomgång: Övningen`, typed out with a click for each character. It takes about seven seconds. It is the only place that names the keys: arrows, full stop to fire, comma to brake. **Enter starts the mission at once, typed out or not** (decision 70.7). Note whether the beginner read it to the end.
- The ship starts at rest with its nose up, in a hall without gravity. It has 99 lives, fuel that never runs out, and the brake as its equipment (`Broms` on the display).
- The display shows one step at a time: the line `> Steg n av 6, …` and one goal, `[ ] …`. When a step is done, the next text is typed and a checkpoint is saved.
- A ship that is lost comes back at the checkpoint of its step, and the display says `> Ingen fara. Du börjar om vid det steg du var på.`
- The results say `Övningen: uppdraget klart`, then a summary, the table, and `Stjärnor …   tid … s, bränsle 0, skada …`. Three stars ask for 120 s and at most 30 damage; two for 300 s and at most 100.

**The six steps, and what to note at each.**

| Step | On the display | What it takes | Note |
|---|---|---|---|
| 1 Vrid | `Steg 1 av 6, vrid: styr åt vänster tills nosen pekar på måltavlan, och skjut den.` | A target lies to the left. The cannon hits it only with the nose turned at it. **The step is a target to shoot, because a mission cannot see which way the ship points** (decision 73.2). The step's text does not name the fire key; the briefing did. | Did they find Left? Did they find the full stop? Did they fly off instead of turning? |
| 2 Gasa | `Steg 2 av 6, gasa: vrid nosen mot ringen åt andra hållet och gasa in i den.` | A ring to the right, about 700 e away. | Did they overshoot? Did they notice that the ship keeps going? |
| 3 Bromsa | `Steg 3 av 6, bromsa: stanna i nästa ruta. Använd bromsen, eller vänd nosen bakåt och gasa.` | Be inside the next square at 10 e/s or less. **It can be made without the brake**, by turning round and burning, and the text says so (decision 73.11). | **Which way did they stop:** comma, turning round by hand, or the Down arrow and thrust? Did they find the comma key at all? How many times did they fly through the square too fast? See P1 on the briefing's words for the Down arrow. |
| 4 Sväva | `Steg 4 av 6, sväva: över plattan snett nedåt drar tyngden. Håll dig i rutan där i fyra sekunder med korta gaspådrag.` | A square over a pad, down and to the right, where a field pulls down. Four seconds inside it, in all. | Did they find the square? Did they crash on the floor? Did short bursts come by themselves? |
| 5 Bana | `Steg 5 av 6, bana: flyg ett varv runt Klotet utan att landa. Sikta bredvid planeten, så böjer den banan.` | One lap round the planet Klotet, inside its pull, without landing. Leaving the pull, landing or being lost starts the lap over. The display should also say `Fullt varv! +200`. | How many tries? Did they land or crash on Klotet? Did they use the dotted predicted path? |
| 6 Slunga | `Steg 6 av 6, slunga: porten kräver mer fart än motorn ger. Flyg tätt förbi Järnklotet med full gas och vidare genom porten.` | Pass the gate at the far right at 500 e/s or more. The engine alone gives 450 in open space. `Fart` on the display shows the speed. | How many tries? Did they hit Järnklotet? Did they see why the first try was too slow? |

Fill in as you watch:

```
Beginner: (who; flown anything like it before?)        Briefing read to the end: (yes / no)
Step   Began (clock)   Ships lost   Hesitated or stuck at   Said
1 Vrid
2 Gasa
3 Bromsa        stopped with: (comma / turned round / Down arrow / other)
4 Sväva
5 Bana
6 Slunga
Results at (clock):        Stars:        tid … s, skada …
Help given: (none / at step …: what)
```

**Answer questions 1 and 2 now, and T1–T3, before you read on.**

*Decisions met here:* 67.2, 70.7, 73.2, 73.3, 73.8, 73.9, 73.11.

## 3. The core: an easy mission, Slungan, as a player meets it (10 min)

**This part decides nothing.** It informs questions 4 and 6, T4–T9, and the decisions listed at its end. Slungan is the campaign's second mission and opens when Övningen is won.

**The campaign list and the lock.**
1. In the main menu choose `Spela`. The setup still says `Uppdrag`. Go Down once to the row `Uppdrag`.
2. Under the menu stand the chosen mission's briefing and the campaign: `Kampanjen Stjärnvägen`, its description, and eleven lines. The chosen one has a `>`. Övningen should show the stars the beginner earned, as `*` and `·`. Slungan is open and shows `···`. The nine after it say `låst: vinn först …`.
3. Press Right once: `Slungan`. Press Right once more: `Snålskjuts (låst)`. The last row now says `Starta` … `låst`, and the cursor cannot go there. Press Left once, back to `Slungan`.
4. Go Down four times (`Regler`, `Svårighetsgrad`, `Spelare 1`, `Starta`) and press Enter.

**The briefing and the board.** `Genomgång: Slungan` is typed out at 40 characters a second, with a click for each character but a space. Let it finish once and listen. Then press Enter.

**The mission.** From its files:
- **The briefing says:** the speed gate lets through only what comes faster than the engine alone can go. The moon Månen circles Fyrklotet and passes the gate once a lap (70 s). Wait for it, fly close behind it at full thrust and let it sling you through the gate. Keep off the moon's surface: it pulls harder than the engine.
- **Winning:** through the gate at 540 e/s or more (`[ ] Genom fartporten i minst 540`). Optional: a sling past the moon (`( ) Slunga dig förbi Månen (valfritt)`).
- **Clock and lives:** 240 s, three lives. The ship has the afterburner on the comma key here, not the brake. Nothing on screen says so but `Efterbrännare` on the display (P7).
- **Stars:** one for winning; two within 100 s and 60 damage; three within 30 s, 14 fuel and 10 damage. The game does not show these limits anywhere (P6).
- **The scripted run: 22 s, fuel 10.7, no damage. That is a machine's time:** it knows where the moon will be and never misses.
- A ship that comes to rest on the moon cannot lift, and is not brought back. The clock ends the mission (decision 73.6).

**While you fly, try these.**
1. **The map.** Hold N. The whole level should fill the pane: the field's edge as a frame, the bodies where they are now, the moon's orbit as a circle, the gate ringed as a goal, and your ship as a ringed dot in your colour. The radar is gone while it shows. Let go, and the world comes back.
2. **Aerobatics.** A pass round the moon should show `Slunga! +100` for two and a half seconds, and `Nära passage! +50` if you came very close. The sum stands as `Flygkonst … p`.
3. **The typed line.** Each new `> …` text is typed from its first character, with the same click.
4. **A lost try.** If you lose, the results offer `Nästa match`, which flies the mission again without the briefing, and `Till menyn`.

**After it.**
1. The results type the summary first, then the table, the stars' line, each goal, and a line `Flygkonst: spelare 1 … p` if you flew a stunt. The results ignore keys for their first second and a half. After a win the only row is `Till menyn`.
2. Choose `Spela` again and look at the campaign list. Slungan should now show its stars, in the list and in the row `Uppdrag`, and Snålskjuts should be open.
3. **The recording.** In a terminal, in the folder `fysix2`:

   ```
   grep -h '^setup mission' flygningar/*.replay
   ```

   There should be a line for each mission flown from the menu, such as `setup mission missions/slungan.json data/rules/modern.json medium …`. The files are called `duell-….replay` (P4). **You cannot watch a recording:** the game has no screen that plays one back. The builder's tests play recordings back and compare the end. Keep the files, so that the builder can play yours back.
4. **Your progress file.** `~/.fysix2/framsteg.json` should name the missions won and their stars.

*Decisions met here:* 70.1, 70.2, 70.3, 70.6, 70.7, 70.8, 73.4, 73.5, 73.6, 73.7, 73.8, 73.10.

## 4. The core: a hard mission, Kometen (12 min)

**This part decides nothing.** It informs questions 5 and 6, T10 and T11, and the decisions at its end.

Kometen is the campaign's last mission. Its builder says it asks for the most exact flying (`docs/adr/0075`). **From the menu it is locked until the nine before it are won** (P2). So here you read its briefing in the setup and fly it as a test play from the editor. A test play has no briefing, no results screen and no stars, and is not recorded. It has a panel in the upper right corner that shows the time, the fuel and the damage.

1. Choose `Spela`, go Down to `Uppdrag` and press Left until it says `Kometen (låst)`. From `Övningen` that is once. Read the briefing under the menu. Press Esc.
2. In the main menu choose `Editor` (Down twice, Enter).
3. At the top of the panel on the right is a list of files with the button `Öppna`. Choose `missions/kometen.json (uppdrag)` and click `Öppna`. The line under the canvas should say `Öppnade missions/kometen.json.`
4. Press F5, or click `Provspela`. On a Mac's keyboard F5 may need the fn key. Esc ends the test play; F5 starts another.
5. Change nothing. Leave the editor with the button `Lämna`.

**The mission.** From its files:
- **The briefing says:** a probe sits on the comet that circles the star Glöden, and it must come home to the station. The comet goes faster than a landing allows. Catch up with it and match its speed. Sink to its surface nose up, with the engine off for the last stretch. Hook the probe with the tether, lift, and carry it home. Let go of it over the drop. The tether's key is Enter.
- **Winning:** land on the comet (`landa`); then leave the probe at the drop by the station (`sonden`, hidden until the landing). Optional: stand on the comet within 40 s (`snabbt`). The panel names the goals by those names and says `pågår`, `nått` or `misslyckat`.
- **Clock and lives:** 240 s, three lives. The comet goes round in 60 s, at 157 e/s. A landing takes at most 60 e/s against the ground.
- **Stars, which a test play does not give:** two within 150 s and 60 damage; three within 62 s, 19 fuel and 10 damage. When `sonden` turns to `nått`, read `Tid`, `Bränsle` and `Skada` off the panel. The test play ends two seconds later.
- **The scripted run: 44 s, fuel 13.6, no damage. A machine's time.**

**What to look for.**
- **The landing.** `> Landad! Sonden ligger intill. …` and `Landning på rörlig kropp! +100`.
- **The cargo.** The probe is drawn as a sand-coloured crate with a band and a ring on top.
- **The tether.** Enter hooks the nearest cargo within 80 e that is in sight. The tether is a line from the ship that sags while slack and is straight while it pulls: white, yellow from half its breaking pull, red near the break. Enter again lets go. A hard yank breaks it. Nothing tells you that it broke but the line going away (decision 75.6).
- **The weight.** With the probe in tow the ship is heavier. `Massa` and `Acceleration` on the display may show it; I did not check that they do.
- **A probe that is lost** is put back in the comet's way: `> Sonden kom bort och ligger åter i kometens bana. …`

*Decisions met here:* 68.1, 75.5, 75.6, 75.8, 75.9, 75.10.

## 5. The core: build a mission in the editor (25 min)

**This part decides** the second half of the plan's check: question 3.

The recipe builds a small mission on a new level: fly to a zone, carry a cargo there, and stay alive. One event shows a text at the start. The other opens a door, saves a checkpoint and counts when the ship comes into the zone. **No shipped level has a door** (P5), so this is also where you see one.

Every word and key below is read from the code, the texts and the editor's tests. I have not worked the window. Where the editor does something else, note it and go on your own way: a mission of your own design counts as well.

**Before you begin.**
- The tools are buttons in the tool bar, and each has a key. So have `Provspela` (F5) and `Ångra` (Ctrl+Z, or Cmd+Z).
- A typed value is taken when you press Enter in its field, or click elsewhere.
- **After you type in a field, the keyboard stays in that field.** Until you press Esc once, or click on the canvas, the tool keys, F5 and Ctrl+Z do nothing. The buttons always work: when a key does nothing, click the button. Do not press Esc twice: with no field and no tool in hand, Esc leaves the editor.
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
1. In `Del` choose `texter och namn`. Click `Ny text`. In `Text 1: Text` type `Haka i lasten med Enter och bär den till zonen.` Keep it under 125 characters: the display does not wrap (decision 73.9). Try an å, ä or ö.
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

**D. Save (1 min).** Under the list of files is a text field with the button `Spara som egen`. Type `w7-prov` and click the button. The line under the canvas should say `Sparad som banor/w7-prov.json med uppdraget missions/w7-prov.json.` Do not use a shipped mission's name (`slungan`, `budet` …): own and shipped missions share a folder name (decision 74.1).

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

2. Fly to where you can see the door. Press F7 once: the last line says `… event-2`. Press F8. On a Mac's keyboard these may need the fn key.
   - The door should draw back into its end over three seconds. What is out of it is a wall with yellow stripes. A yellow chevron at its end points the way it moves. A faint outline shows where it can come. It makes no sound.
   - The panel should add `… s  event-2 (för hand)`, and `counter-2 = 1` while `counter-1` stays 0.
3. Fly to the cargo, press Enter to hook it, carry it into the zone, and press Enter again to let go.
   - `goal-1` and `goal-2` should turn to `nått`.
   - Coming into the zone should **not** set `event-2` off again: it happens once, and you have set it off (decision 71.2).
   - The test play ends by itself two seconds after the mission is won. Esc ends it sooner.

**F. A test play from the checkpoint (1 min).** Back in the editor, with `Del` at `uppdraget`, scroll down to the button `Provspela från kontrollpunkten`. Before any checkpoint was saved, that row said `Inget provspel har sparat en kontrollpunkt än.` Click it.
- The play should begin at the moment you pressed F8: the panel's time is not 0, the door is open, `counter-2 = 1`, and both events are in the list.
- The ship is where it was at that moment, not at the checkpoint's cross (decision 71.4).
- If the line under the canvas says `Provspelet når inte längre kontrollpunkten …`, note it. That a checkpoint saved by an event set off by hand can be started from is read from the code; no test I found shows it.

**G. Open it again (1 min).** Press Ctrl+N, or click `Ny`. In the list of files choose `missions/w7-prov.json (eget uppdrag)` and click `Öppna`. The line under the canvas says `Öppnade missions/w7-prov.json.`, the mission tool is in hand, and `Del` lists your three goals and two events.

**Answer question 3 now, and T12–T16.**

*Decisions met here:* 67.1, 67.2, 71.1–71.8, 73.1, 73.9.

---

*Parts 6–8 can be done in any order.*

## 6. A campaign of two missions (8 min, optional)

**This part decides nothing.** It informs T17 and decisions 74.1–74.9, 70.2 and 71.1.

1. In the editor, press 1 (the digit in the top row), or click `Kampanj` in the tool bar. The panel's title says `Kampanj: Ingen kampanj är öppen.` Click `Ny kampanj`.
2. In `Namn` type `W7-kampanjen` and press Enter. In `Beskrivning` type a line.
3. In `Lägg till uppdrag` choose `Övningen (missions/ovningen.json)`. Then choose your own, last in the list: `W7-provet (missions/w7-prov.json)`. The page now has `Uppdrag 1` and `Uppdrag 2`.
4. Under `Uppdrag 2: Öppnas av`, tick `1: Övningen`.
5. Click `Spara kampanjen`. The line under the canvas should say `Kampanjen är sparad som campaigns/w7-kampanjen.json.` The tool bar's `Spara` still saves the level.
6. **The check.** Click `Uppdrag 2: Flytta upp`. `Fel och varningar` should begin with a line `Fel: campaign: …`: a mission cannot be opened by one that comes after it. Press Ctrl+Z, or click `Ångra`. With the campaign tool in hand, undo is the campaign's.
7. **Open it again.** In the list of files choose `campaigns/w7-kampanjen.json (egen kampanj)` and click `Öppna`.
8. Leave the editor and look at the setup. **The game offers neither your mission nor your campaign** (decisions 71.1 and 74.1).

## 7. The other eight missions (optional, about 7 min each)

**This part decides nothing.** It informs questions 6 and 7, and the decisions in the last column.

Fly them in the campaign's order from the menu, as far as you get: each win opens the next. Or open any of them in the editor and press F5, as in part 4. For each mission, answer the four lines under the table.

**Every scripted time below is a machine's.** The script reads the world, works out its aim and never hesitates. It shows that the keys can do it, not that a person will. The three-star limits are the script's numbers with about a third to spare.

| # | Mission; Right presses from `Övningen` | The briefing, in short | Winning; optional goal | Clock; lives | Two stars; three stars | Scripted run (a machine's) | Decisions |
|---|---|---|---|---|---|---|---|
| 1 | Övningen; 0 | Part 2 | Six steps | none; 99 | 300 s, damage 100; 120 s, damage 30 | 73 s | part 2 |
| 2 | Slungan; 1 | Part 3 | Part 3 | 240 s; 3 | 100 s, damage 60; 30 s, fuel 14, damage 10 | 22 s, fuel 10.7 | part 3 |
| 3 | Snålskjuts; 2 | Reach the lane Fyrleden in the north at 450 or more, having burnt at most 2.5 fuel: the gauge must not show under 98. A short push south, fall under the giant Jätten, burn the rest nearest it | In the lane at 450 on 2.5 fuel; round Jätten at close range | 150 s; 1 | 80 s, damage 50; 45 s, damage 20 | 35 s, fuel 2.4 | 73.5, 73.6 |
| 4 | Budet; 3 | Carry a fragile box on the tether from the quay to the far station, round the planet Stenklotet. Thrust and brake gently. Let go with Enter over the station | The box left there with at most 60 damage; with at most 5 | 180 s; 3 | 100 s, damage 60; 55 s, fuel 9, damage 10 | 41 s, fuel 6.5 | 68.1, 73.3 |
| 5 | Bogseringen; 4 | A wreck falls toward Blyklotet. It weighs more than twice your ship; with it in tow the engine gives a third. A tether yanked taut breaks. Match its speed, stretch the tether gently, then pull to the yard. Do not wait | The wreck left in the yard; it neither strikes the planet nor takes new damage | 180 s; 3 | 100 s, damage 60; 44 s, fuel 20, damage 10 | 32 s, fuel 14.3 | 75.2, 75.3, 75.6 |
| 6 | Krökta skott; 5 | A turret stands behind a heavy planet and jams your weapons wherever it sees you. Only in the planet's shadow does the cannon work, and no straight shot gets there. Aim just outside the planet's rim and let gravity bend the shots | The turret destroyed; its radar mast destroyed first | 180 s; 3 | 60 s, damage 60; 23 s, fuel 5, damage 10 | 15.4 s, fuel 3.2 | 67.3, 70.6, 76.3, 76.4, 76.5 |
| 7 | Samlaren; 6 | A ring of crystals lies so deep round the gas giant Dimjätten that it pulls harder than the engine. Do not stop there: come in at a slant and let the orbit carry you through the ring. Then thrust along your way until the orbit carries you out, and fly home | Six crystals brought home to the base; a whole lap round the giant | 180 s; 3 | 120 s, damage 60; 54 s, fuel 12, damage 10 | 39 s, fuel 8.0 | 67.4, 75.4, 75.7 |
| 8 | Rivningen; 7 | The depot is a closed bunker. Pressure waves go through walls: one bomb on the middle of the west wall sets off a row of barrels that leads to the reactor. The guard turret covers the west side and does not see you from the north. Drop the bomb from a distance and turn away. Three bombs. **The bomb's key, `-`, is not named** (P7) | The reactor and the store destroyed, and four seconds survived after the reactor goes; the guard turret destroyed | 150 s; 2 | 90 s, damage 60; 45 s, fuel 15, damage 10 | 32.4 s, fuel 10.7 | 76.1, 76.7, 76.9 |
| 9 | Bärgning; 8 | When you reach the liner Aurora it sends out three capsules, which fall toward the star Härden, slowly at first. One that reaches the star loses the mission. Fetch them one at a time with the tether, the one nearest the star first, and let go of each in the sick bay | All three left in the sick bay; none of them damaged | 180 s; 3 | 130 s, damage 80; 82 s, fuel 41, damage 20 | 59 s, fuel 29.5 | 75.1, 75.3 |
| 10 | Tjuven; 9 | Three guards listen for engines: far for one that burns, near for a ship that glides. Take a run-up in the west, at about 200, and let go of the thrust before the hearing range. Only the planet Smygklotet can bend your way round the barrier's end and down into the vault | In the vault, never heard; a sling round Smygklotet | 120 s; 3 | 75 s, damage 60; 37 s, fuel 3.5, damage 10 | 26.9 s, fuel 2.4 | 67.5, 76.6, 76.8, 76.10 |
| 11 | Kometen; 10, or Left once | Part 4 | Part 4 | 240 s; 3 | 150 s, damage 60; 62 s, fuel 19, damage 10 | 44 s, fuel 13.6 | part 4 |

For each mission you fly:

```
Mission:          Tries:      Won: (yes / no)      Stars and line:
From the briefing and the texts alone, I knew what to do: (yes / partly: what was unclear / no)
Doable for a person: (easy / about right / hard but fair / not doable: why)
The star limits: (too strict / about right / too loose / cannot say)
Fun: (1 not at all … 5 very)          Hardest thing:
```

**What the builders flag for a person, by mission.**
- **Krökta skott:** the aim that hits is about 0.8° wide at 900 e. The script works it out. Can a person find it by watching the shots? A curved shot that hits the turret gives no `Krökt skott` points: only a hit on a ship counts (decision 70.6).
- **Tjuven:** the glide that ends in the vault is 2.5° to 4° wide, and about 20 s long. The predicted path shows 6 s (decision 76.6). The guards' hearing range is not drawn, except for one zone (decision 76.8).
- **Samlaren:** can a person hold an orbit where the engine cannot hold the ship?
- **Snålskjuts:** the fuel limit is not on the display. You read it off `Bränsle` (decision 73.5). Burning more loses the mission at once.
- **Bärgning:** the capsules jump from the liner to where they fall from when you arrive (decision 75.1).
- **Bogseringen:** a wreck that strikes the planet is put back and the mission goes on (decision 75.2).
- **Rivningen:** a ship destroyed by the reactor's wave still wins if it has a life left (decision 76.9).

## 8. Extras (optional, 15 min)

**This part decides nothing.** Each item informs a check or a decision.

1. **A cargo that breaks (T10; decision 68.1).** In Budet, let go of the box at speed above the planet, or knock it against a wall. It should break without a blast and stand on the quay again: `> Lådan gick förlorad och står åter på lastkajen.` With more than 60 damage the mission is lost.
2. **A heavy pick-up with the afterburner (flight-lab B3).** In the editor, press V, click your cargo, and set `Massa` to 20. In `Uppdrag`, `Del` `uppdraget`, set `Utrustning` to `Efterbrännare`. Test play: hook the cargo with slack in the tether and hit the comma key. In the judge's runs the tether broke with 30 e of slack or more. Does it feel fair? Does the tether's colour warn you in time (flight-lab N2)?
3. **Towing in a duel (flight-lab N7).** In a duel against a bot or a person, fly beside the other ship and press Enter. Is being towed, or towing, any fun? The towed ship cannot let go; it can only tear loose by dashing past.
4. **Renaming and removing (T19).** In your mission, press V, click the zone, and change `Namn` to `målzon`. Press J: goal 1's `Plats` should say `målzon`. Press V, click the door, and press Delete: the line under the canvas should say `Uppdraget nämner door-1, som inte längre finns i banan; se felen.` Press Ctrl+Z.
5. **A star from a test play (T20).** In `Uppdrag`, `Del` `uppdraget`, click `Ny stjärna`. `Stjärna 1: Tid` starts at 300. Set it from the `Tid` your test play showed.
6. **The other rule set (T21; decisions 73.4 and 76.10).** Start Slungan with `Regler` at `Klassisk`. Under it the engine has no top speed, walls kill, and there is no predicted path. Can you pass the gate without the moon?
7. **A shipped mission in the editor (decision 73.1).** Open `missions/budet.json (uppdrag)` and look through its goals and events in `Del`. Does it look like something built there?

## 9. Questions

**The check.** Answer these first.

1. **The beginner.** Did they complete Övningen? (yes, in … minutes, without help / yes, but with help at step …: what / no: stopped at step … after … minutes)
2. **A beginner?** Was the player a beginner as section "Decided in advance" defines one? (yes / no: why)
3. **Your mission.** Did you build a mission with three goals and two events, save it, open it again and test play it? (yes, by the recipe / yes, my own way / no: stuck at …) And building it was: (easy / fine with the recipe / hard work / not possible)

**The missions.**

4. **Slungan.** Tries: … Won: (yes / no) Stars: … It was: (too easy / about right / hard but fair / not doable). Fun: (1 … 5)
5. **Kometen.** Tries: … Won: (yes / no) Time, fuel and damage on the panel: … It was: (too easy / about right / hard but fair / not doable). Fun: (1 … 5)
6. **The order.** Of the missions you flew, does the difficulty rise in the campaign's order? (yes / uneven: which is out of place / cannot say) Flown: …
7. What did you miss most, or what bothered you most? (one sentence is enough)

**The checks.** Answer the ones whose part you did.

- **T1 The tutorial's texts.** Could each step be understood from its one line? Was any line cut off at the pane's edge? Were 40 characters a second easy to read?
- **T2 The brake.** How did the beginner stop in step 3? Did the briefing's words for the Down arrow, `vänder nosen mot färdriktningen`, mislead them (P1)?
- **T3 The length.** Was the tutorial the right length for a beginner? (too short / about right / too long) Was any step much harder than the others?
- **T4 The board.** Did you hear the click for each character? (yes / no) Is it pleasant, at the briefing, in play and in the summary? (yes / tiring / too loud / too quiet)
- **T5 The briefing.** Enter starts the mission before the text is typed out. Did you, or the beginner, skip text you wanted?
- **T6 The campaign list.** Could you see at a glance what is won, what is open and what is locked? Do `*` and `·` read as stars? Is the whole list on screen, with eleven missions?
- **T7 Stars.** Did the results show the stars you expected? The game never shows the limits (P6): did you miss them?
- **T8 The map.** Did it show the whole level, the moon where it was, its orbit, the goal and your ship? Could you find yourself at once? Is holding the key right while you fly?
- **T9 Aerobatics.** Did `Slunga! +100` and the others appear when you flew them? Did you notice them while flying? Did they feel earned?
- **T10 Cargo.** Could you tell the cargo from the yellow crossed container? Did it swing and drag as something with weight? Was breaking it fair?
- **T11 The tether.** Was hooking easy to do at the right moment? Could you read the tether's slack and its colours? Did it break when you expected? The rope feels: (dead / a little springy / like a rubber band)
- **T12 The forms.** Where did you get stuck? Did the drop-down lists offer what you expected? Did a click in the level choose the right thing?
- **T13 The panel.** Could you read it while flying? Did it show the goals, both counters with their own values, and the events in order?
- **T14 An event by hand.** Did F6, F7 and F8 work? Did they need fn? Did the event happen, marked `(för hand)`?
- **T15 The door.** Could you tell the door from a wall, and see that it moved and which way? Did you miss a sound?
- **T16 The checkpoint.** Did `Provspela från kontrollpunkten` start where you expected? The button does not say how far in the checkpoint was saved (P11): did you miss that?
- **T17 The campaign tool.** Did adding, ordering, unlocking and saving work as you expected? Where did you get stuck? Was it clear that `Spara` saves the level and `Spara kampanjen` the campaign?
- **T18 Sounds.** Hooking, a tether breaking, a goal reached, a stunt, and a mission won or lost make no sound of their own (P12). Which did you miss?
- **T19 Names.** Did the rename follow into the mission, and did removing the door warn you?
- **T20 Star limits from a test play.** Were the panel's numbers enough to set a limit by?
- **T21 Klassisk.** Could Slungan be won without the moon? Should a mission offer that rule set?
- **T22 The screen.** Your screen and window size: … Was any text cut off, overlapping or too small: on the display, in the campaign list, in the editor's panel? With a gamepad, if you tried one: what could you not do?

## 10. Decisions you can give at any time

These are the open questions of the nine decision notes of W7: every one, none answered. The number is the note and its question: 73.4 is question 4 of `docs/adr/0073`. `0072` has no list of questions. Until you answer, what is built stands.

- **Bold** means that the answer bears on a requirement still in progress (section 11).
- **F** means that a "change it" would change a file format: the mission format 1, the campaign format 1 or the level format 7. Those are best answered before W7's gate freezes them.
- "Same as" means that two notes ask one thing. Both numbers are kept; one answer serves both.

| No. | The question | As built | Met in | Same as |
|---|---|---|---|---|
| **67.1** F | FX_R10.01 says a mission is stored in the level file. May it be a file of its own that names its level? | A file of its own, `missions/….json` | 5 D | |
| **67.2** | Should a ship that comes back at a checkpoint take the mission's counters, flags, timers and goals back to what was saved there? | Only its place | 2, 5 | |
| 67.3 | A goal to destroy counts an object caught in a body or gone beyond a soft edge as destroyed. Wanted, or should it be put back and the goal wait? | Counted as destroyed | 7 (6, 8) | |
| 67.4 | In a mission only the player takes pickups. Should computer ships take them, at the risk of a mission that cannot be won? | Only the player | 7 (7) | |
| 67.5 | A guard of the goal `osedd` sees all round. Should guards have a field of view? | All round; farther when the engine burns | 7 (10) | |
| **68.1** | FX_R07.13: should every object a mission names be put back when lost, without the builder marking it? | The builder marks it; cargo is always put back | 4, 8.1 | |
| 70.1 | Should damage for a star count what the shield took, or only the hull's loss? | Shield and hull together | 3 | 71.6 touches it |
| 70.2 F | Should a campaign be able to open a mission when any one of several is won? | When all those named are won | 3, 6 | 74.7 |
| 70.3 | Progress lies in `framsteg.json`, per profile name and for the player without one, not in the profiles' file. Acceptable as the profile "keeping" its progress (FX_R13.09)? | A file of its own | 3 | |
| 70.4 | Should Provflygningen and Provkampanjen stay as a practice campaign? | The note's own addendum says this is settled by `0073`: they are test files now, not shipped. Say if you want otherwise | — | |
| 70.5 | Are the stars of Provuppdraget and Provflygningen fair? | Those missions are not shipped any more. The same question of the shipped ones is 73.8, 75.8 and 76.5 | — | |
| 70.6 | What counts as aerobatics, and the points: a sling 100, a near pass 50 (within a quarter of the body's radius), a lap 200, a curved shot 150 (turned 30°; only a hit on a ship), a landing on a moving body 100. The lines and the worth you want? | As listed | 2, 3, 4, 7 | |
| 70.7 | The briefing starts on Enter at once, typed out or not, and a retry from the results skips it. Should the first Enter show the whole text, or a retry show the briefing? | Starts at once; a retry skips it | 2, 3 | |
| 70.8 | The map is held on a key of its own (N; Tab for player 2), not toggled. Is holding right? Should it be offered from the pause too? | Held; not in the pause | 3 | |
| 71.1 F | Should the setup offer the player's own missions, as it offers own levels? | Own missions are built, saved and test played in the editor only | 5, 6 | 74.1 |
| 71.2 | An event set off by hand happens without its conditions, and even when it has already happened. Should it judge its conditions and leave a spent event alone? | Always happens | 5 E | |
| 71.3 | A test play from a checkpoint winds the earlier play forward, and is refused when the level or mission has changed so that the play no longer gets there. Acceptable? | Wound forward | 5 F | |
| 71.4 | In a test play from a checkpoint the ship is where it was when the checkpoint was saved. Should it be moved to the checkpoint's place? | Where it was | 5 F | |
| 71.5 | The panel's keys are F6, F7 and F8, and cannot be changed. Other keys, or the mouse? | F6, F7, F8 | 5 E | |
| 71.6 | Should star limits by damage count as the test play shows it, so that the test play is their basis? | The note's later addendum says both now read one number, shield and hull | 5, 8.5 | 70.1 touches it |
| 71.7 | New goals, events and names are called `goal-1`, `event-1`, `counter-1`, in English, whatever the language. Wanted? | English | 5 | `0066` question 5 (W6's decision H) asks the same of groups |
| 71.8 | Goals, events, conditions and actions cannot be moved up or down. Is moving wanted? | Added last; removed | 5 | |
| **73.1** | "Byggda i den egna editorn" (FX_R09.16): the missions were written as files by their builder, in the form the editor saves; each opens in the editor and saves back the same bytes. Does that count, or shall a person build them in the window? | Written as files | 8.7 | |
| **73.2** F | The tutorial's first step shows rotation by a target to hit. Right, or shall the mission format get a goal or trigger for the ship's heading? | A target | 2 | |
| 73.3 F | The briefings name player 1's shipped keys. With other keys, another seat or a gamepad they are wrong. Shall a text be able to name the keys the player has? | Shipped keys, written out | 2, 4 | 75.10 |
| **73.4** F | A mission can be started under either rule set. Under Klassisk the gates of Slungan and of the tutorial's last step need no moon. Shall a mission fix its rule set, or the setup offer no choice? | Either | 3, 8.6 | 76.10 |
| 73.5 | A goal's fuel limit and time limit are not on the display. Shall it show what a goal has left? | Not shown | 7 (3) | |
| 73.6 | A ship that cannot lift is not brought back in a mission. Shall it come back at its checkpoint, or is "such a mission has a clock" the rule for builders? | Not brought back; the clock ends it | 3 | 75.7 answers it for one mission |
| 73.7 F | The missions' texts are in Swedish only. Shall missions carry both languages? | Swedish | 2–7 | |
| 73.8 | Are the star limits fair once flown? Is a tutorial of 75 s for a script the right length for a beginner? | The builder's, from a script | 2, 3 | 75.8 and 76.5 ask it of their missions |
| 73.9 | The display does not wrap a mission's text; one longer than the pane is cut off. Shall it wrap? | One line, at most 125 characters | 2, 5 C | |
| 73.10 | The names: the campaign Stjärnvägen; the levels Övningsfältet, Månporten, Jätten, Budvägen; the bodies Klotet, Järnklotet, Fyrklotet, Månen, Jätten, Stenklotet. (The mission Snålskjuts' level is not the race level Snålskjutsen.) | As listed | 2, 3, 7 | 75.9 and 76.11 list the rest |
| **73.11** F | The third step can be made without the brake. Shall it ask for the brake alone? That needs a trigger or goal that sees the equipment used. | With or without | 2 | |
| 74.1 F | Should the setup offer the player's own missions and campaigns, with a choice of campaign? Own missions then need a folder name of their own. | Not offered; the folder name `missions/` is shared with the game's | 5 D, 6 | 71.1 |
| 74.2 | With the campaign tool in hand, Undo, Redo and the check's list are the campaign's; saving it is a button of its page. The wanted division, or a window of its own? | As described | 6 | |
| 74.3 | A campaign's file name is made from its name. Should the builder type a file name, as for a level? | From the name | 6 | |
| 74.4 F | A first mission that waits for a later, open one is refused. Wanted, or should the order shown and the order of unlocking be free of each other? | Refused | 6 | |
| 74.5 | A mission removed from a campaign stays named by the missions it opened, until the builder turns the name off. Should removing it take it out? | Stays named, listed as an error | 6 | |
| 74.6 | The key 1 takes the campaign tool, since every letter is taken. Acceptable, or no key? | 1 | 6 | |
| 74.7 F | "Any one of several" opening a mission is not built in the tool either. | All of those named | 6 | 70.2 |
| 74.8 F | "Texter" in FX_R11.19 is read as the campaign's name and description. Are other texts meant, such as one shown when the campaign is finished? | Name and description | 6 | |
| 74.9 | A level made for missions only, with no whole mission in hand, has its start point judged with one ship and the tuning's engine. The right ship? | As described | — (the editor's check) | |
| 75.1 | Bärgning's capsules are sent out, with a jump, when the ship comes to the liner. Right, or shall they fall from the start and be lost after 36 s? | Sent out on arrival | 7 (9) | |
| 75.2 | Bogseringen's wreck is put back when it strikes the planet. Shall a wreck that strikes end the mission? | Put back | 7 (5) | |
| 75.3 F | A cargo cannot start with a velocity, so nothing falls in a decaying orbit. Shall cargo get one? | At rest | 7 (5, 9) | |
| 75.4 F | A pickup cannot go in orbit; Samlaren's crystals lie still. Shall a pickup be able to follow an orbit? | Still | 7 (7) | |
| 75.5 F | "Land on a body" is asked as "landed, inside a zone that holds only that body". Shall the goal `nå en plats` take a body? | A zone | 4 | |
| 75.6 F | No trigger sees the tether break, so no text can tell the player. Shall there be one? | None | 4, 7 (5) | |
| 75.7 | Samlaren's atmosphere destroys a ship that sinks into the giant, so that it comes back. The right answer to 73.6 for this mission? | Destroyed, and back at the base | 7 (7) | 73.6 |
| 75.8 | The order Bogseringen, Samlaren, Bärgning, Kometen, and their star limits: do they rise, and are they fair? | The builder's; the merged order of all eleven is `0076`'s addendum, made without playing | 4, 7 | 73.8, 76.5 |
| 75.9 | The names: the levels Blyklotet, Kristallringen, Härden, Kometbanan; the bodies Blyklotet, Dimjätten, Härden, Glöden, Kometen; the liner Aurora. | As listed. Two planets are called Blyklotet (P14) | 4, 7 | 73.10, 76.11 |
| 75.10 | The briefings name Enter as the tether's key for player 1. | Written out | 4, 7 | 73.3 |
| 76.1 | Ammunition that runs out: the cannon runs on energy that comes back; the only rounds are bombs. The idea Vakten was not built for it. Shall a weapon that destroys ships take rounds, or a level limit the energy? | Energy comes back | 7 (8) | |
| 76.2 F | A goal for a loose object brought to a zone; the idea Gruvan was not built for lack of it. Shall `leverera last` count any named object at rest in the zone, or the format get a goal? | Only a cargo let go from the tether | — (not built) | |
| 76.3 | Krökta skott's jamming is zones that forbid fire, laid where the turret sees. Good enough, or shall a turret jam what it sees? | Zones | 7 (6) | |
| 76.4 | A turret's shots destroy another turret. Wanted? | They do | — (found while building) | |
| 76.5 | The star limits are a machine's: Krökta skott's three stars ask for 23 s, and the script needs 15 s because it works the aim out. Shall the limits be set from a person's play, at this playtest? | From the script | 7 | 73.8, 75.8 |
| 76.6 | The predicted path is 6 s long; Tjuven's glide is about 20 s. Shall a mission be able to ask for a longer path, or is finding it by trying the point? | 6 s | 7 (10) | |
| 76.7 | Pressure waves go through walls, and Rivningen is built on it. The physics you want, or shall a wall shelter what is behind it? Then Rivningen is built anew. | Through walls | 7 (8) | |
| 76.8 | What the guards see is not on the display. Shall it show a guard's sight? | One zone is drawn, a little outside one guard's range | 7 (10) | |
| 76.9 | The goal `överleva` counts a ship that was lost and has a life left. In Rivningen a ship destroyed by the wave still wins. Right? | Still wins | 7 (8) | |
| 76.10 F | Either rule set: under Klassisk walls kill and there is no predicted path, which makes Tjuven and Krökta skott much harder. | Either | 8.6 | 73.4 |
| 76.11 | The names: the levels Skuggsidan, Depån, Spärren; the planets Blyklotet and Smygklotet; Tornet, Radarmasten, Vakttornet, Reaktorn, Förrådet, Valvet, Hörhållet. | As listed | 7 | 73.10, 75.9 |

**63 questions:** 5 of `0067`, 1 of `0068`, 8 of `0070`, 8 of `0071`, none of `0072`, 11 of `0073`, 9 of `0074`, 10 of `0075`, 11 of `0076`. Four pairs ask the same thing: 70.2 and 74.7; 71.1 and 74.1; 73.3 and 75.10; 73.4 and 76.10.

**From the flight-lab judge** (`docs/waves/W7/flyglabb-vajer.md`), not from a decision note: whether the heavy pick-up with the afterburner is fair (B3; part 8.2); whether the springy rope feels right (N6; T11); whether towing in a duel is fun (N7; part 8.3).

---

*If you are playing, you need read no further, except the form in section 14 and the signature in section 15. No answer is written in below. The answers are yours, and are written in word for word only once you have given them.*

## 11. Traceability: the requirements, and the step that lets a person judge each

The status is as in `docs/krav/krav.yaml` at `b99de43`: of W7's 80 requirements, 64 are `klar` and 16 `pågår` (15 Ska, 1 Bör). The plan's gate criterion 2 asks that every Ska requirement of the wave is `klar`.

- No W7 requirement has a `manuell:` line, so no answer here closes a requirement by itself (P9).
- The plan's gate criterion 4 asks for the human check, signed, "med en rad per krav som vilar på den".

**In progress.**

| Requirement | Why it is in progress | The step that lets a person judge it | What your answer can do |
|---|---|---|---|
| FX_R02.16 the tutorial teaches six things, one at a time | Whether it teaches is for a person (`krav-oberoende-a.md`, D1 a); rotation, the brake and Klassisk are questions | **Part 2, Q1 and Q2**; T1–T3; 73.2, 73.4, 73.11 | **Decides the check.** With Q1 "yes, without help", Q2 "yes" and your signature it can be set to `klar`, once it has a `manuell:` line (P9) |
| FX_R09.16 a tutorial and ten missions, built in the editor | 73.1; the missions have not been through the mission review (P10) | Parts 2–4 and 7; part 8.7 | 73.1 decides the reading. Q4–Q6 inform it |
| FX_R10.01 a mission's parts, "lagrat i banfilen" | 67.1 | Part 5 D: two files are saved | 67.1 decides it |
| FX_R10.09 checkpoints save the mission's state, and a ship goes on from there | 67.2 | Part 2: lose a ship in step 5 or 6. Part 5 F | 67.2 decides it |
| FX_R07.13 objects a mode or mission needs are put back | 68.1; flags and balls come in W8 | Part 4; part 8.1 | 68.1 decides the mission half |
| FX_R09.01.03 the mode Mission, later for 2–4 | 2–4 players come with FX_R09.12, in W8 | Parts 2–4: one player | Nothing; it waits for W8 |
| FX_R10.04, FX_R10.04.32 events; "spela ett ljud eller byt musik" | The music is W9's | Part 5 C 3, the optional sound | Impression of the sound half |
| FX_R10.04.08, FX_R10.04.14, FX_R10.05 counters, flags and timers read by name | No test has a second counter or timer (`krav-oberoende-b.md`, D5) | Part 5 E 2: `counter-2` changes and `counter-1` does not | **A person's look does not replace the test.** It tells the builder whether to expect a fault |
| FX_R10.04.10, FX_R10.04.11 the player lands; the player is destroyed | No test has a computer ship land or be destroyed (D4) | Part 2: `Ingen fara. …` comes when the beginner's ship is lost. The missing half cannot be seen in a shipped mission | Needs a test |
| FX_R10.12 names follow a rename; a removal warns | No test renames what a condition names (D2) | Part 8.4 | Impression. Needs a test |
| FX_R11.16 (Bör) the test play shows time, fuel, top speed and damage | The top speed and a level alone are barely asserted (D1) | Part 5 E: compare `Toppfart` with `Fart` on the display. Part 8.5 | Impression. Needs a test |
| FX_R11.21 the test play's panel | No test has two counters in the panel (D3) | Part 5 E; T13, T14 | Impression. Needs a test |

**Done on tests, but resting in part on what only a person can judge.** Each decision note says so under "Not shown by a test".

| Requirement | What no test shows | Part; check |
|---|---|---|
| FX_R01.11, FX_R10.14, FX_R11.11 missions built in forms, without programming | A person building one in the window (`0071`). **The second half of the plan's check** | **Part 5, Q3**; T12 |
| FX_R01.09 played alone, against computer ships and in missions | Shown through the game's logic, not the window (`krav-oberoende-a.md`, N2) | Parts 2–4 |
| FX_R10.07 the board, typed with sound | How the click sounds; whether 40 characters a second reads well | Parts 2, 3; T1, T4, T5 |
| FX_R10.08 goals on screen, in the world and on the radar | The rings and dots are counted, not matched to their goals | Parts 2–4 |
| FX_R10.10, FX_R13.06 stars; FX_R10.11 the campaign and its locks | Whether the limits are fair; whether the list reads | Part 3; T6, T7 |
| FX_R13.05 aerobatics | Whether stunts feel earned and are seen in flight | Parts 2–4; T9 |
| FX_R16.08 the map | How it looks; whether it reads at a glance | Part 3; T8 |
| FX_R04.24, FX_R06.04.08, FX_R07.03.12 the tether and cargo | How a cargo flies, swings and breaks to the hand and the eye; the tether's colours | Parts 4, 5, 8; T10, T11 |
| FX_R07.03.06, FX_R10.04.24 doors | How a door reads to a player. No shipped level has one (P5) | Part 5 E; T15 |
| FX_R11.28 a test play from a checkpoint | Whether it starts where a builder expects (71.3, 71.4) | Part 5 F; T16 |
| FX_R11.19 campaigns put together in the editor | Whether the page reads and can be worked by mouse (`0074`) | Part 6; T17 |
| FX_R10.06, FX_R10.04.25–.27, .30, .31, FX_R08.13 events that change gravity, set off waves, start timers and move the camera | A player never meets them: no shipped mission uses them (P5) | Not covered. Build them in part 5 if you wish |

**How the answers are read.**
- Questions 1–3 need what they ask for: the minutes, the step, "without help". A general "yes" or "fine" does not answer them.
- A "yes" to a decision you did not try yourself is written as given "without your own check" (`docs/adr/0009`).
- **Where the answers go:** W7's gate report (`docs/waves/W7/grindrapport.md`, written at the gate), under "Beställarens svar", as `docs/adr/0009` says: the question and the answer, word for word; the date, and where the answer was given; nothing beyond what the answer covers. You are told that your answer is written in, and where.
- **After the playtest,** the playtest leader reads your answers, the log and the recordings, and writes `docs/waves/W7/spelprov-resultat.md`.

## 12. What the builder cannot verify, and only play can tell

- **Sound.** Whether the typing click is pleasant at the briefing, in play and in the summary. Which silent things need a sound (P12). Nothing has been heard by anyone who built or reviewed W7.
- **Feel.** How the tether hooks, pulls, swings and breaks in the hand. Whether a landing on the comet can be flown by a person. Whether the brake and the afterburner on one key, differing by mission, confuses.
- **Fun.** Whether any of the ten missions is fun, and whether the idea of each comes across: the sling, the fall past the giant, the orbit through the ring, the chain of blasts, the glide.
- **Doable.** Every mission is won by a script that holds only player 1's keys. The script's timing and aim are a machine's. In Krökta skott it works out an aim 0.8° wide; in Tjuven a glide 2.5° to 4° wide. Whether a person finds either is not known.
- **Fair.** Whether the star limits, set from the script's runs with a third to spare, can be reached. Whether the difficulty rises in the campaign's order, which was set at a merge without playing.
- **Teaching.** Whether a beginner learns the six things from the tutorial, and keeps them in Slungan.
- **How it looks on your screen.** The texts were measured to fit a pane 1 280 pixels wide. A narrower window cuts them off. The campaign list has eleven lines under a briefing. The editor's tool bar wraps to three rows, and the mission's page is long. No reference image of W7's screens has been approved (P10).
- **Gamepads.** A gamepad has no button for the tether (`0068`), so the four cargo missions cannot be flown with one. Whether it has one for the map is not checked. The briefings name keyboard keys only (73.3).
- **The keyboard.** Whether `-` is the key marked so on your keyboard, and whether F5–F8 need fn.
- **The build that is played.** You play after W9. W8 plans missions for 2–4 players and more ship classes; W9 plans music, more sound and the look. This protocol cannot know what they changed (P17).

The author of this protocol has read the code, the data and the documents. They have not started the program, seen the screen or heard anything.

## 13. For the builder: what was checked, and findings

**Scope.** Checked 2026-12-03 against commit `b99de43` (the tip of `w7`), in a worktree of its own.
- **Run:** only `git`, and short Python scripts that read the mission, level, campaign and editor-default files and `krav.yaml`.
- **Not run:** no Gradle task, no test, no game window. Nothing seen or heard.
- **Changed:** nothing but this file. Nothing was committed.

**Read.**
- **Plan and requirements:** the plan's W7 section and gate criteria; every W7 requirement in `krav.yaml`.
- **ADRs:** `0067`, `0068`, `0070`–`0076`, each to its last addendum.
- **Reports:** `krav-oberoende-a.md`, `krav-oberoende-b.md` and `flyglabb-vajer.md` in full; W6's and W5's protocols.
- **Data:** the eleven mission files, their levels, `campaigns/stjarnvagen.json`, `data/settings.json`, `data/editor/defaults.json`, `data/editor/mission.json`, `text/sv.json`.
- **Code:** as in the table below.

| Claim in the protocol | Where (read, not run) |
|---|---|
| The main menu's rows | `GameFlow.java` 950–957 |
| The modes' order; Left once from `Duell` gives `Uppdrag`; the mission's rows; which rows can be chosen | `DuelSetup.java` 54–60, 322–331, 429–523, 549–560; `MenuList.java` |
| A locked mission's row and start row; the campaign's lines | `GameFlow.java` 502–506, 786–836; `Stars.java` |
| The briefing's screen; Enter starts at once | `GameFlow.java` 512–520, 988, 1085–1091 |
| The results' rows after a win and after a loss; their lines; the 1.5 s | `GameFlow.java` 108, 537–543, 963–968, 1300–1383 |
| Player 1's keys | `assets/data/settings.json` 6–18 |
| The Down arrow turns the nose against the motion | `InputMapper.java` 375–380 |
| A recording's file name and setup line; nothing plays one back for a person | `FlightFiles.java` 62–72; `DuelRecording.java` 106–127; `Replay.java` 115–123; a search for callers of `DuelRecording.play` finds tests only |
| The display's mission lines | `GameView.java` 836–867; `sv.json` 160–200 |
| The editor's tool keys, in the order of `Tool`, and its help line | `EditorModel.java` 91, 503–556; `EditorSession.java` 84–128; `sv.json` 297. The 24 letters match the help line one for one |
| Keys reach the editor only when no field has the keyboard; Ctrl or Cmd | `EditorScreen.java` 214–226, 282–286 |
| The file list's order and words; `Spara som egen`; the status lines | `EditorModel.java` 1096–1113, 1146–1226, 1256–1340; `sv.json` 289–306, 988–991 |
| A new level: four start points, no objects; F5 starts from the first | `EditorDefaults.java` 56–58; `defaults.json`; `EditorModel.java` 452–456 |
| What a new mission, goal, event, action, text and counter start as | `MissionEditor.java` 107–160, 408–420; `mission.json`; `EditorDefaults.java` 164–182 |
| The mission's rows, labels and choices; what a click fills in; the status words | `MissionRows.java` 87–145, 367–405, 843–1050; `MissionFields.java` 456–520; `sv.json` 658–840, 939–991; `EditorMissionTest.java` 89–186 |
| A text field is taken on Enter or when it loses the keyboard; a button row shows its label only | `PropertyPanel.java` 78–86, 108–126 |
| The panel's lines; F6, F7, F8 | `TestPanel.java` 29–35, 79–96, 105–189; `sv.json` 1040–1062; `TestPlayPanelTest.java` 151–171 |
| A test play: player 1 alone, the mission's own start, medium at first, ends 2 s after the mission; Esc ends it | `GameMatch.java` 38, 322–395, 508–510; `GameFlow.java` 314–329, 609–628 |
| A checkpoint is kept as the play's steps, commands among them, and wound forward | `GameMatch.java` 93–108, 394–396, 425–463; `TickInput.java` 13 |
| The campaign page's rows and saving | `CampaignTool.java` 163–190, 240–425; `sv.json` 992–1036 |
| Each mission's briefing, goals, clock, lives and stars | `assets/missions/*.json`, read by script |
| The scripted runs' times and fuel | `0073`, `0075` and `0076`, "Stars". The builder's numbers; not run by me |

**Assumed.**
- That `tee` passes the game's log through, as W4–W6 assumed.
- That libGDX names keys by their place on an American keyboard (W4's F4).
- That Java's `%.0f` rounds a half up, so that 97.5 units of fuel show as 98, as Snålskjuts' texts need.
- That a match's input listeners are given each step's commands, so that an event set off by hand is among a checkpoint's steps.

**Not checked.**
- Anything in the window: layout, sizes, whether the side panel scrolls, how long anything takes.
- The slow tests and the chaos runs' counts.
- Whether an own level with the modes `duell` and `uppdrag`, as part 5 saves it, is offered by the setup without a notice.

No obstacles (*Hinder*). One defect (*Brist*), P1. The rest, P2–P17, are notes (*Notering*). They are numbered P so as not to be taken for the keys F5–F8.

| No. | Severity | What | Where | Why it matters, and proposal |
|---|---|---|---|---|
| P1 | **Brist** | The tutorial's briefing says of the Down arrow: `nedåtpil vänder nosen mot färdriktningen`. The key turns the nose against the motion. In Swedish, "vända nosen mot" something reads at least as readily as "toward" it | `assets/missions/ovningen.json` 5; `InputMapper.java` 375–380 (`atan2(-vy, -vx)`); `en.json` 150 ("Turn against travel") | The briefing is the only place that names the keys, and step 3 is about stopping. A beginner who reads "toward" and tries the key finds it does the opposite, on the wave's own human check. Proposal: `nedåtpil vänder nosen bakåt, mot färden`, or words to that effect. The settings' `Vänd mot färden` (W3) has the same doubt. T2 asks. I judge the wording, not a beginner: none has read it |
| P2 | Notering | Each mission of Stjärnvägen is opened by the one before, and the game has no way round it. A tester reaches mission 11 from the menu only after ten wins | `campaigns/stjarnvagen.json`; `GameFlow.java` 502–506 | The hard missions are the ones most in need of a person. Part 4 flies Kometen as a test play from the editor: no briefing, results, stars or recording. Proposal: a way to open every mission for a playtest. Without code, a `~/.fysix2/framsteg.json` of the form `{ "formatVersion" : 1, "won" : [ { "player" : "", "mission" : "missions/ovningen.json", "stars" : 1 }, … ] }` with a line per mission should do it (`ProgressDef`; the sample `format/src/test/resources/progress/v1/framsteg.json`). Not tried; it would also overwrite real progress |
| P3 | Notering | A person cannot watch a recording. `DuelRecording.play` is called by tests only | Search of `*/src/main`; `DesktopLauncher.java` 47–60 | "A mission's recording played back" can be shown to the customer only as a file with a `setup mission …` line. Part 3 says so. Proposal: after the playtest, play the customer's `.replay` files back in a test and report the result |
| P4 | Notering | A mission's recording is saved as `duell-<stamp>-<n>.replay`, and the log says `Duellen sparad i …` | `FlightFiles.java` 62–72 | Misleading when the files are read after a playtest. Proposal: name it by the mode |
| P5 | Notering | No shipped level has a door. No shipped mission uses the actions for the camera, a sound, gravity, an orbit, an explosion, sending a group, a door, a turret's team, giving a pickup or a timer. Only the tutorial saves a checkpoint | A script over `assets/levels/*.json` and `assets/missions/*.json`: `doors` is empty in all; the actions used are `text`, `showGoal`, `setGoal`, `counter`, `flag`, `move`, `end` and, in Övningen, `checkpoint` | FX_R07.03.06, FX_R10.04.24–.27, .30–.32, FX_R10.06 and FX_R08.13 are `klar` on tests (or in progress for the music), but a player of the shipped game never meets them. As W6's F1. Part 5 has the customer build a door, a checkpoint and a sound. Proposal: one campaign mission with a door and a camera move |
| P6 | Notering | The game never shows a mission's star limits to the player: not in the setup, the briefing or the results. They are visible only on the mission's page in the editor. The results show time and fuel as whole numbers; Tjuven's limit is 3.5 fuel | `GameFlow.java` 786–803, 1338–1346; a search for uses of `MissionDef.Star` in `client-core` finds the editor only | "Are the star limits fair" is asked of limits the player cannot see. Section 7's table gives them. T7 asks. Proposal: show the next star's limits under the briefing or in the results |
| P7 | Notering | Three keys are told nowhere but in `Inställningar`. Rivningen's texts say "släpp bomben" and never name the key (`-`), though the cargo missions name Enter. No text mentions the map (N). The tutorial teaches the comma as the brake; in Slungan, Krökta skott, Rivningen and Tjuven the same key is the afterburner | `assets/missions/rivningen.json` 5, 18, 24; `ovningen.json` 5; the `start.ability` of each mission; `settings.json` 12–17 | A player who learnt the game from the tutorial has not been told of the bomb or the map. Parts 3 and 7 tell the customer. Proposal: name the bomb's key in Rivningen, and the map somewhere in the tutorial; 73.3's placeholder would cover all of it |
| P8 | Notering | After a lost mission the row that flies it again reads `Nästa match`. After a won mission there is only `Till menyn`; flying it again for more stars goes through the main menu and the setup | `GameFlow.java` 537–543, 963–968; `DuelSetup.java` 318–320 | The words are the duel series'. Proposal: `Försök igen` for a mission, and offer it after a win too |
| P9 | Notering | No W7 requirement has a `manuell:` line. FX_R02.16 is in progress and rests on the human check | `krav.yaml`; `krav-oberoende-a.md`, D1 a | The gate report has to say which requirements rest on this check (gate criterion 4). Section 11 proposes: FX_R02.16 on Q1 and Q2, and FX_R01.11 on Q3. Proposal: `manuell: docs/waves/W7/grindrapport.md` on FX_R02.16 |
| P10 | Notering | `docs/waves/W7/` holds no report by the mission critic, the telemetry analyst or the image reviewer | `ls docs/waves/W7` at `b99de43` | Their questions for the playtest are missing here. `0076`'s addendum says the missions "have not been through the mission review". Add their questions when the reports come |
| P11 | Notering | The button `Provspela från kontrollpunkten` does not show how far in the checkpoint was saved. `0071` says it does. The session's row carries the seconds as its value; the window draws a button row's label only | `MissionRows.java` 243–262; `PropertyPanel.java` 78–86 | A builder cannot tell which checkpoint is offered. T16 asks. Proposal: put the seconds in the button's label |
| P12 | Notering | W7 adds one sound, the typing click. Hooking, a tether breaking, a door moving, a goal reached, a stunt, a checkpoint and a mission won or lost have none | `assets/sounds/`; `AudioDirector.java` (of the mission's events it handles `MissionSound` only) | `0068` says a door has no sound; the others are not said anywhere I found. Some may be W9's. T15 and T18 ask which are missed |
| P13 | Notering | The editor keeps the latest test play's checkpoint when another level or mission is opened, or a new one made | `EditorModel.java` 168, 1228–1240 (`opened()` does not clear it), 1484–1488 | `Provspela från kontrollpunkten` then offers another mission's checkpoint. By the code it is refused with words about a changed level, unless the other mission happens to save a checkpoint in the same step at the same place. Not run. Proposal: clear it in `opened()` |
| P14 | Notering | Two different planets are called Blyklotet: the one in Bogseringen's level, which is also the level's name, and the one in Krökta skott's level Skuggsidan. The two missions follow each other in the campaign | `0075` "Bogseringen"; `0076` "Krökta skott"; both briefings | Two builders chose the name side by side. 75.9 and 76.11 ask about names. Proposal: rename one |
| P15 | Notering | The Waves' `Fiender` and a mission's `Svårighetsgrad` are one choice: changing one changes the other | `DuelSetup.java` 68, 76–89, 555 | A customer who set the Waves to `svåra` in W6's protocol meets Tjuven's guards at `svår`. Part 2 says to check the row |
| P16 | Notering | That a test play can start from a checkpoint saved by an event set off by hand is not shown by a test I found: `CheckpointPlayTest` presses no panel key | `CheckpointPlayTest.java`; `GameMatch.java` 394–396 | Part 5 F does exactly that, and asks the customer to note a refusal. Proposal: a test, since a builder will often reach a checkpoint that way |
| P17 | Notering | The customer plays after W9. W8 plans missions for 2–4 players (FX_R09.12) and more ship classes in the setup; W9 plans music and more sound | `krav.yaml`; the plan, W8 and W9 | Row counts in the setup and the words on screen may not hold. Proposal: before the customer plays, re-check every key and count here, and say in the gate report which build was played |

## 14. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W7/spelprov-anteckningar.md`.

```
Date:              Build (commit):              Computer, screen, window size:
Beginner: (who; flown anything like it before?)

Part 2:  briefing read to the end: …
  step 1 at …   step 2 at …   step 3 at … (stopped with: …)   step 4 at …   step 5 at …   step 6 at …
  results at …   stars …   ships lost …   help given: …
1:
2:
3:
4:
5:
6:
7:
T1:      T2:      T3:      T4:      T5:      T6:
T7:      T8:      T9:      T10:     T11:     T12:
T13:     T14:     T15:     T16:     T17:     T18:
T19:     T20:     T21:     T22:
Missions flown (part 7), one line each: mission, tries, won, stars, understood, doable, limits, fun, hardest:

Decisions (the number, then the answer; leave out what you do not want to answer):
  67.1:    67.2:    68.1:    73.1:    73.2:    73.4:    73.11:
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
