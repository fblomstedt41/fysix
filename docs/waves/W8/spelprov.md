# Playtest W8: teams, modes and ships

You need **four people at one computer**: two on the keyboard and two with gamepads, as the game ships. The core takes about an hour and a half with all four, and it is all the gate needs. Everything else (long matches, duels against the named bots, the mother ship, a mission flown together, the ranking and a tournament, atmospheres) takes about two and a half hours more. Most of it needs only one or two of you.

**All of it is optional.** The build goes on either way (`docs/adr/0037`). Anything you do not answer stays unconfirmed until you do. Answer in the chat whenever you like, for example "1: all five, 2: none, 3: 4/4/3/4/4". Or write in `docs/waves/W8/spelprov-anteckningar.md`. A form to copy is in section 15, and the signature line is in section 16.

**The build this was checked against.** Every key, row, word on screen and level fact below was read on 2026-12-10 in the files and code of commit `f298626`, the tip of branch `w8` (first written for `cf3bc71`; brought up to date for `0094`, per-mode limits and Belägringen's texts, and `0095`, gamepads that drive every action). I have not started the game, and I did not run Gradle. **You will play after W9, and W9 will change the build:** its plan has a menu and text pass, a new font, sound and look. So before you play, ask the builder to check this protocol against the build you will play, to say what W9 changed in the menus, the texts and the team modes, and to write that build's commit in your answers.

## On one page

| Part | Time | Who | |
|---|---|---|---|
| 1 Start: devices, profiles | 15 min | all four | |
| 2 **The core:** the five team modes, one counted match each | 65 min | all four | **decides the gate** |
| 3 Two long matches on Brunnarna | 25 min | all four | informs |
| 4 One person and three bots | 10 min | one | optional |
| 5 Duels: the named bots, the classes, Bastionerna's shelters | 25 min | one or two | optional |
| 6 The mother ship: Belägringen | 15 min | one | optional |
| 7 A mission together: Samlaren by two, three and four | 15 min | two to four | optional |
| 8 The ranking and a tournament | 30 min | all four | optional |
| 9 Atmospheres, in the editor | 10 min | one | optional |
| 10 Questions | 10 min | all four | |

**The core (90 min):** parts 1, 2 and 10.

**Short version (60 min).** Part 1, then the counted match of each mode in part 2 (A1, B1, C1, D1, E1) without the second matches, then questions 1–3. That answers the plan's check.

**What is new in W8, in a sentence each.** Five team modes, each with three shipped levels: `Strid`, `Erövra flaggan`, `Samlarkamp`, `Boll` and `Håll zonen`. Free places are filled by named bots. Four ship classes (`jagare`, `spanare`, `bombare`, `försvarare`), four new weapons (the spreader, the rocket, the homing missile, the laser), and two new pieces of equipment (`hopp` and `sköldstöt`). A mother ship in parts, in the new mission Belägringen. Missions for two to four players (only Samlaren takes more than one). A ranking between profiles, and a tournament. Atmospheres on bodies, which only the editor gives: no shipped level has one. Since the gate's fix round, a gamepad drives every action (`0095`), and Samlarkamp and Håll zonen have their own limits of points (`0094`).

## Decided in advance

- **Questions 1, 2 and 3 decide the check, and nothing else does.** They are the plan's human check for W8 (`docs/genomforandeplan.md`, "W8 Lag, lägen och skepp"), word for word: *"Fyra personer spelar varje läge."*
- **"Every mode" is read as the five team modes** that the plan's deliveries name first: Strid, Erövra flaggan, Samlarkamp, Boll and Håll zonen. The duel, the race, the Waves and the missions were checked in earlier waves. A mission flown together (part 7) is new in W8 too, but it is not in the reading. This reading is mine, as the playtest leader. If you want missions together in the check, say so before you start.
- **The check is passed if all four of these hold:**
  1. **Four people played each mode.** For each of the five modes there is at least one *counted match*. Four different people play; you may be one of them. They need not be beginners.
  2. **A counted match** is one where all four seats (`Spelare 1` to `Spelare 4`) are people, played on one of the mode's shipped levels, with the time and limit part 2 gives, to its end: a team reached the limit, or the time ran out. A match left from the pause does not count.
  3. **The five counted matches use all five team levels:** Dubbelstjärnan, Månkarusellen, Brunnarna, Vågskålen and Fyrklövern, one each. Part 2 assigns them so.
  4. **Nothing broke a counted match,** and in each mode at least three of the four people knew what to do to score by the end of it (question 3). "Broke" means: the game froze or closed, a seat's controls did not work, a ship got stuck so that its person could not play on, or the match did not end at its time. A counted match broken this way does not count; play another.
- **Why "three of four understood" and not "fun".** The plan asks that four people *play* every mode. A mode that people cannot follow has not really been played. Whether it is fun is asked too (question 4), but it does not decide the check: W9 is the wave of feel. If you want fun to decide, say so before the first match. A rule changed afterwards does not count.
- **What a "no" means:**
  - **A mode not understood by two or more:** the words, the display or the level is changed, and four people (they may be the same four) play that mode again on a later build.
  - **A fault:** it becomes a fix, with a lab scene or a test that shows it, and the match is played again.
- **The rest decides nothing.** Questions 4–9, the checks T1–T26 and the decisions of section 12 become fixes, values to try, or proposed changes to requirements. No requirement of W8 has a `manuell:` line in `docs/krav/krav.yaml`, so no requirement's status waits on this playtest. The gate does.
- **No answer stops the build.** The W8 gate is passed only when you have answered questions 1–3 and signed section 16.

## What to note while you play

- **For each match:** the mode, the level, who sat where and in which class, the score at the end and how it ended (limit or time). A box to fill in is under each match.
- **Anything that froze, stuttered, was cut off, overlapped or looked wrong:** where, and what you had just done.
- **Anything that surprised you:** a ship that came back without being shot, a flag that went home by itself, a ball that let go.

The log goes to `flygningar/spelprov-w8.log`. Every match is saved in `flygningar/` as a recording. **A team match is saved under the name `duell-….replay`,** and the log says `Duellen sparad i …` for it, as for a duel. Its first line says which mode it was (section 14, N2). A recording plays back only in the build that made it. Keep the files, and write the commit you played in your answers.

**The screen text is in Swedish.** Below, what you see on screen is written `like this`. Distances are in the game's unit e. A fighter is 12 e across.

| On screen | Means |
|---|---|
| `Spela`, `Turnering`, `Flyglabb`, `Editor`, `Inställningar`, `Profiler`, `Avsluta` | the main menu's seven rows. `Turnering` is new, second |
| `Läge`: `Duell`, `Lopp`, `Lopp, först i mål`, `Vågor`, `Uppdrag`, `Strid`, `Erövra flaggan`, `Samlarkamp`, `Boll`, `Håll zonen` | the modes, in the order Right steps through them. From `Duell`, Left once is `Håll zonen` |
| `Bana`, `Regler` | the level, the rule set |
| `Mål`: `flest poäng`, `först till 3 poäng` … | the limit: most points when the time is out, or the first team to a number. Each mode has its own choices and default (`0094`): Strid, Erövra flaggan and Boll 3, 5 or 10, default 3; Samlarkamp 10, 20 or 30, default 20 (a point a crystal); Håll zonen 30, 60 or 100, default 60 (a point a second held) |
| `Tid`: `2 min`, `3 min`, `5 min`, `10 min` | the match's length |
| `Skepp` | how many ships in all, people and bots: 2 to 16 in Strid, Erövra flaggan and Boll, 2 to 8 in Samlarkamp and Håll zonen, and at most the level's start points |
| `Lag`: `två lag`, `alla mot alla` | two teams, or each ship for itself. Dimmed and fixed at `två lag` in Erövra flaggan and Boll |
| `Spelare 1` … `Spelare 4`: `människa`, a profile's name, `bot Bruno, medel`, `ingen` | who flies the seat: a guest, a profile, the seat's named bot at a level, no one |
| `   skepp och utrustning`: `jagare, efterbrännare` | the seat's class and piece of equipment |
| `   bomber 4`, `   missiler 6`, `   minor 2` | the rounds of the class's second weapon |
| `   liv`, dimmed and empty | lives: endless in a team mode |
| `Starta`; `minst två spelare` | start; why it cannot start |
| `jagare`, `spanare`, `bombare`, `försvarare` | the classes: Fighter, Scout, Bomber, Defender |
| `efterbrännare`, `broms`, `hopp`, `sköldstöt`, `ingen utrustning` | afterburner, brake, jump, shield pulse, none |
| `Röda 1 - Blå 0` | the score in two teams. Red is team 0, blue team 1 |
| `Poäng 2, bäst 3` | the score all against all: yours, and the best |
| `95 s kvar, först till 20`; `95 s kvar` | the time left, and the limit |
| `Du bär flaggan: hem till basen!` | you carry the enemy's flag |
| `Er flagga står hemma`, `… är tagen`, `… ligger tappad`, `… är på väg hem` | your team's flag: at home, taken, dropped, on its way home |
| `Kristaller 2 av 3` | crystals carried, of the most a ship can carry |
| `Du drar bollen` | the ball is on your tether |
| `Tillbaka om 2 s` | your ship was lost and comes back |
| `Skrov 80   Sköld 50`; `Energi …   Bränsle …` | hull and shield; energy and fuel |
| `Fart 230   Spridare (energi)` | speed, and the first weapon |
| `Hopp   Missiler 6`; `Hopp om 4 s` | the equipment and the second weapon's rounds; the jump charging |
| `Röda laget vann  3 - 1`; `Oavgjort  2 - 2`; `Bot Ada vann  …` | a team match's results title |
| `Till menyn`; `Nästa match` | the results' rows: to the menu; the next match, shown only while a series is undecided (not, as I read the code, after a team match) |
| `Paus`: `Fortsätt`, `Avbryt matchen` | pause in a match: go on, leave it |
| `Härskaren: sköld 120`; `Kärna 100 %, motor 85 %`; `Torn 3/4, skrov 11/12, hangar 2` | the mother ship's three lines on the display, shown while you are within 1 200 e of it |

## 1. Start (15 min)

1. Make sure the screen is awake and the sound is on.
2. In the folder `fysix2`, run:

   ```
   mkdir -p flygningar && ./gradlew run 2>&1 | tee -a flygningar/spelprov-w8.log
   ```

   The `-a` matters if you start the game more than once (part 6): without it the second start wipes the first log.
3. The window opens at 1280 × 720. It can be made larger, and no smaller than 1024 × 640. With four people on one screen, make it as large as you can: the screen splits in four when the ships part.
4. In the menus, Up and Down choose a row, Enter picks it, and Esc goes back. Left and Right change a row's value. Rows that cannot be chosen are dimmed and skipped.

**The four seats' controls.** As the game ships, players 1 and 2 share the keyboard and players 3 and 4 have gamepads (`Inställningar`, rows `Styrning, spelare 1` to `Styrning, spelare 4`; the row `Enhet` there says `tangentbord` or `handkontroll 1` …). Since `0095` a gamepad drives every action a keyboard player has. I read these from the shipped settings and the code; the pad's buttons are named as on an Xbox pad (on a PlayStation pad A is Cross, B Circle, X Square, Y Triangle, LB/RB are L1/R1, LT/RT are L2/R2, Back is Share or Select):

| Action (`Inställningar`) | Player 1 | Player 2 | Players 3 and 4, on a gamepad |
|---|---|---|---|
| Turn (`Sväng vänster`, `Sväng höger`) | Left and Right arrows | A and D | left stick. Shipped as `peka dit`: the ship turns toward where the stick points |
| Thrust (`Gas`) | Up arrow | W | right trigger (RT), without steps |
| Nose against the motion (`Vänd mot färden`) | Down arrow | S | press the left stick (L3) **while it is at rest**; a tilted stick wins |
| Fire the first weapon (`Skjut`) | full stop | left Shift | A, or RB |
| Equipment: afterburner, brake, jump or pulse (`Förmåga`) | comma | Q | B, or LB |
| Second weapon: bomb, missile or mine (`Andra vapnet`) | `-` (on a Swedish keyboard maybe the key marked `+`, right of 0) | R | X |
| Tether: hook the ball; press again to let go (`Vajer`) | Enter | F | left trigger (LT), pulled past half |
| Zoom out fully, while held (`Zooma ut helt`) | M | E | Y |
| Zoom in, zoom out (`Zooma in`, `Zooma ut`) | L, K | 2, 1 | d-pad up, d-pad down |
| Map, while held (`Karta`) | N | Tab | Back |
| Pause | Esc | Esc | Start |
| In the menus | arrows, Enter, Esc | | left stick steps, A chooses, **Start goes back** |

**Back no longer pauses** or goes back in the menus; it shows the map. Start does both. The menus' help line at the bottom still names only the keyboard's keys (`Enter väljer`, `Esc tillbaka`); `0095` leaves that to W9.

**Check the gamepads first (5 min).** `0095` was written without a gamepad: nothing of this layout has been pressed on a real pad. So before part 2, with both pads plugged in (T23):
1. In `Inställningar`, `Styrning, spelare 3` (then `4`): does every row name a control (`A / RB`, `RT`, `tryck vänster spak`, `LT`, `styrkors upp`, `Back` …), and are the names the ones on your pad? On a PlayStation or Nintendo pad they differ: are the Xbox names clear enough?
2. In `Tangenttestare` (in `Inställningar`), hold A, X, LB, LT and tilt the stick at once: does the line `Handkontroll 1: …` show each?
3. In a match (a quick duel will do, or part 2's first match), each action once on a gamepad: fire with A and with RB; the equipment with B and with LB; the second weapon with X (a Scout's missile, a Bomber's mine, a Fighter's or Defender's bomb); the tether with LT in Boll (hook the ball, pull again to let go); the map on Back while held; the zoom steps on the d-pad; full zoom on Y; and the nose against the motion by pressing the left stick while it is at rest.
4. Start pauses and resumes; Back does not pause.
5. Later, as you play: does pressing the stick for the turn against the motion turn the ship by mistake, or come by mistake when the stick is pushed hard? Is LT for the tether easy to find in Boll? Would you choose other buttons?

If a pad's control does nothing, note which, and swap that person to a keyboard seat for the counted matches. A seat whose controls did not work spoils a counted match (see "Decided in advance").

**Profiles, for the ranking (5 min, optional but used in part 8).** `Profiler`, `Ny profil`: type a name, Enter. Make one for each of you. In a match, a person's seat row then cycles through the profiles: press Right on `Spelare n` until it shows your name. Matches between profiles on different teams are ranked; a guest's (`människa`) are not.

## 2. The core: the five team modes (65 min)

**This part decides the check:** questions 1, 2 and 3.

**Setting up a team match.** In the main menu, `Spela` is the top row: press Enter.
1. **`Läge`:** press Right from `Duell` five times for `Strid`, six for `Erövra flaggan`, seven for `Samlarkamp`, eight for `Boll`, or Left once for `Håll zonen`. Under the rows stands the level's description.
2. **`Bana`:** Left or Right to the level named below. Each mode offers its three levels in this order:
   - Strid: Dubbelstjärnan, Månkarusellen, Fyrklövern
   - Erövra flaggan: Dubbelstjärnan, Brunnarna, Vågskålen
   - Samlarkamp: Månkarusellen, Brunnarna, Vågskålen
   - Boll: Dubbelstjärnan, Brunnarna, Fyrklövern
   - Håll zonen: Månkarusellen, Vågskålen, Fyrklövern
3. Leave `Regler` as it is.
4. **`Mål`** starts at the mode's own default: `först till 3 poäng` in Strid, Erövra flaggan and Boll, `först till 20 poäng` in Samlarkamp, `först till 60 poäng` in Håll zonen. A choice made in one mode stays with that mode. **`Tid`** starts at `3 min`. Set them as the match says.
5. **`Skepp`** starts at `4`. **With four people and `Skepp 4` there are no bots.** Set `Skepp 8` where the match says so: the four free places are then flown by medium bots named Ada, Bruno, Cleo and Dag.
6. **`Lag`:** `två lag` unless the match says `alla mot alla`.
7. **The seats.** `Spelare 1` and `Spelare 2` start as `människa`; `Spelare 3` and `Spelare 4` start as `ingen`. On each, press Right until it says `människa` or your profile's name.
8. **The classes.** On each seat's `skepp och utrustning`, press Right or Left until it reads the class the match gives that seat. From `jagare, efterbrännare`, Right goes through `jagare, broms`, `jagare, hopp`, `jagare, sköldstöt`, `jagare, ingen utrustning`, then the same five for `spanare` (Right 5 is `spanare, efterbrännare`), `bombare` (Right 10) and `försvarare` (Right 15, or Left 5), and round.
9. Go down to `Starta` and press Enter.

**The teams are made by the seats' order, not chosen.** In two teams, `Spelare 1` and `Spelare 3` are red, and `Spelare 2` and `Spelare 4` blue. The bots of the free places then go red, blue, red, blue: Ada and Cleo red, Bruno and Dag blue (read in `DuelSetup`). So with the shipped keys, the two people sharing the keyboard are on different teams. Sit accordingly.

**The class rotation.** So that everyone flies every class once, the counted matches give the seats these classes. Take the equipment you like, but in A1 and B1 let one person try `hopp` and one `sköldstöt`.

| Counted match | `Spelare 1` (red) | `Spelare 2` (blue) | `Spelare 3` (red) | `Spelare 4` (blue) |
|---|---|---|---|---|
| A1 Strid | jagare | spanare | bombare | försvarare |
| B1 Erövra flaggan | spanare | bombare | försvarare | jagare |
| C1 Samlarkamp | bombare | försvarare | jagare | spanare |
| D1 Boll | försvarare | jagare | spanare | bombare |
| E1 Håll zonen | free choice | free choice | free choice | free choice |

**Change places between matches** so that, over the five, each person flies at least once on the keyboard and at least once on a gamepad.

**After each counted match**, before the next one, each person answers question 3 for that mode (did you know what to do to score?), question 4 (fun, 1–5) and question 5 (fair?). One line each in the box under the match is enough.

Each mode below has a **counted match** (A1, B1 …) and a **second match** (A2, B2 …) that informs but does not count. After a match choose `Till menyn` and `Spela` again; the setup should keep your choices (if it does not, note it).

### A. Strid (13 min)

**The rules (read in `0081`):** a team scores a point for each enemy ship its ships shoot down. A ship lost to a wall, a body or its own shot gives no one a point, and costs nothing. Lives are endless: a lost ship comes back at its team's start point after `Tillbaka om … s`.

**A1, counted: Fyrklövern, `två lag`, `Skepp 8`, `först till 3 poäng`, `3 min`.** Four planets in a ring; the middle, where their pulls cancel, is open.
- **The classes:** can you tell the Scout from the Fighter at play zoom, and see which way the Defender points (T4)? Does your class feel different from the others (T1)?
- **The new weapons** (T2): the Scout's spreader is a fan of five shots, its missiles (`-`, or R) turn toward a target and fall in gravity. The Bomber's rocket explodes with a small wave; its mines lie where dropped. The Defender's laser is a line in its colour that fades in a quarter second; it does not bend in gravity and takes a lot of energy.
- **The jump and the pulse** (T3): `hopp` moves the ship 120 e along its nose at once, stopping short of a wall, and then charges for 6 s (`Hopp om … s`). `sköldstöt` empties your shield into a small wave: it pushes ships within 160 e and hurts only within about 40 e. Does either feel worth its slot? The jump makes no sound.
- **The bots of the free places** are drawn as the computer's ships, not in a player's colour; their team is the ring round them. Can you tell your teammates at a glance (T4)?
- **The shared camera** (T5): while the ships are near each other the screen is shared, and splits when they part. In a shared view the camera now zooms out, and may raise the picture, so that no ship, flag, ball, crystal, base or zone lies under a display or the radar; where nothing clears all of it, the radar fades over what is under it. Does that read as help or as a jolt?

**A2, informs: Dubbelstjärnan, `alla mot alla`, `Skepp 4`, `flest poäng`, `3 min`.** Each for himself. The display shows `Poäng …, bäst …`.
- Any class a must or a trap (T1)? Did a ship lost on its own feel as if it should cost a point (decision 81.2)?

```
A1 Strid, Fyrklövern:  seats (person, class, equipment): 1 …  2 …  3 …  4 …
   ended: (limit / time) at … s, score Röda … - Blå …     faults: …
   understood (each of 4, yes/no): …   fun (1-5 each): …   fair: …
A2: score …   notes: …
```

### B. Erövra flaggan (13 min)

**The rules:** each team's flag stands in its base. Touch the enemy's flag to take it (`Du bär flaggan: hem till basen!`); the carrier is heavier. Bring it into your own base to score, **but only while your own flag stands at home.** A carrier shot down drops the flag where it was, and it falls. A dropped flag goes home at once when a ship of its own team touches it.

**B1, counted: Dubbelstjärnan, `Skepp 4` (people only), `först till 3 poäng`, `3 min`.** Two planets stand askew between the bases.
- **The flag** (T8): at home in its base, taken, carried (the pennant over the carrier), dropped and returned. Can you follow it? Did `Er flagga …` on the display tell you what you needed?
- **The return by touch:** your dropped flag goes home the moment a teammate touches it. Is that right, or should it be carried home (decision 81.1)?
- **A home flag in the way:** a flag standing at home is an object and stops shots, the laser's beam too (architecture review, N6). Did that happen? Did it feel like a rule or a fault?
- **The camera** on this level is the image review's first case: does your own ship or the flag ever end up under a display or the radar (T5)?

**B2, informs: Vågskålen, `Skepp 8`, `först till 3 poäng`, `3 min`.** One heavy planet between the bases.
- **Bots on the flag** (T8): does a bot settling onto the planet to return a dropped flag look like a pilot or a glitch? Does a cautious bot turning away from your carrier read as a character or as a weak teammate? Did a bot chase someone who shot it down rather than the flag carrier (its grudge)?
- **Alive?** Among bots, a flag match seldom reaches three in two minutes, and the first point comes after about a minute. Did this feel alive, or were there long stretches with nothing to do (T7)?

```
B1 Erövra flaggan, Dubbelstjärnan:  seats: 1 …  2 …  3 …  4 …
   ended: (limit / time) at … s, score …     faults: …
   understood: …   fun: …   fair: …
B2 Vågskålen: score …   notes: …
```

### C. Samlarkamp (13 min)

**The rules:** crystals stand at their places. Touch one to take it, up to three (`Kristaller 2 av 3`); each makes the ship heavier. Bring them into a base of your team, or a white base that is every team's, and each scores a point; they then stand at their places again at once. A carrier shot down drops its crystals.

**C1, counted: Vågskålen, `två lag`, `Skepp 8`, `först till 20 poäng` (the default), `3 min`.**
- **The limit.** A point is a crystal brought home. At the old default of 3 a match among bots was over in about 22 s, before anyone met; so `0094` gave Samlarkamp its own limits (10, 20, 30) and the default 20. Among bots, first to 20 ends a three-minute match at about 1.5 to 2.5 minutes on every level. **Does 20 feel right?** Too long, too short? Would most points at the time be better (decision 94.1) (T7)?
- **A loaded Bomber on the planet** (T10): a Bomber with three crystals cannot lift straight up off Vågskålen's planet. The flight-lab judge measured it stuck under full thrust for about two minutes, until enough fuel had burnt. It gets away by tilting, by a jump, or with the afterburner. Nothing on the screen says so. If it happens to you: did you find the way out? Should the game tell you?
- **The bases** (T4): can you tell your team's base from the white one that is every team's?

**C2, informs: Månkarusellen, `två lag`, `Skepp 8`, `flest poäng`, `3 min`.** Two moons go round a planet; most crystals and both bases lie outside the pulls.
- Three at most, and a crystal brought home back at its place at once: is that the game you want (decision 81.4)?
- The camera's second case: crystals near the bottom middle of this level could not all be cleared of the radar, so the radar fades over them. Is the fading enough to see a crystal (T5)?

```
C1 Samlarkamp, Vågskålen:  seats: 1 …  2 …  3 …  4 …
   ended: (limit / time) at … s, score …     faults: …
   understood: …   fun: …   fair: …
C2 Månkarusellen: score …   notes: …
```

### D. Boll (13 min)

**The rules:** the ball lies loose at its place, falls in gravity and can be pushed. Hook it with the tether (`Vajer`: Enter for player 1, F for player 2, LT on a gamepad) within about 80 e, and drag it into the other team's goal, its base. The tether breaks if you pull too hard. After a goal the ball goes back to its place.

**D1, counted: Brunnarna, `Skepp 8`, `först till 3 poäng` (the default), `3 min`.** A cave where everything falls; the ball lies on the floor between two hanging slabs, and must be lifted to the other team's base.
- **Lifting the ball** (T9): can you hook it off the floor and lift it? Among bots, a goal came in about half of the two-minute matches on this level. **Was your four-against-four match goalless, or nearly?**
- **The tether breaks easily** (T9): at full thrust from rest, a ship takes up 10–40 e of slack with the ball without breaking it, 0–15 e with the afterburner, and the Defender's afterburner breaks it even taut. Is that the challenge Boll should have, or a frustration (flight-lab judge, N2)?
- **A jump on the tether** can yank it, and break it. Rule or fault (T3)?
- **The camera's third case:** on Brunnarna the camera may raise the picture, so that the floor comes up over the radar with empty space below it. Does that feel right (T5)?
- **On a gamepad** the tether is LT, pulled past half; pull again to let go. Could the people on gamepads hook and drag the ball as well as those on the keyboard (T23)?

**D2, informs: Fyrklövern, `Skepp 4` (people only), `först till 3 poäng`, `3 min`.** The ball lies in the saddle in the middle, where a ship stands still with a light hand on the thrust.

```
D1 Boll, Brunnarna:  seats: 1 …  2 …  3 …  4 …   (devices: …)
   ended: (limit / time) at … s, score …   goals: …   tethers broken: …   faults: …
   understood: …   fun: …   fair: …
D2 Fyrklövern: score …   notes: …
```

### E. Håll zonen (13 min)

**The rules:** a zone is a ring, two white circles, round a place or round a moving body. A team that **alone** has ships in a zone holds it, and the ring fills faintly in its colour. It scores a point for each whole second it holds. A zone with ships of two teams is held by no one.

**E1, counted: Månkarusellen, `två lag`, `Skepp 8`, `först till 60 poäng` (the default), `3 min`.** Each zone is a ring round a moon, and moves with the moon round the planet. To hold it you must keep pace with the moon. A point is a second held alone, so 60 is a minute; `0094` gave Håll zonen its own limits (30, 60, 100) and the default 60.
- **Keeping pace** (T11): could you stay inside a moving ring? Did the ring's fill show who held it?
- **Each team holds its own zone.** The bots now ride with the moons and hold their zones (`0092`, D1). Among bots, each team held the zone nearest it and the two never met: with no limit both teams reach about 173 points and most matches draw; at first to 60, the team that arrived first wins at about 67 s. **A limit does not solve that** (`0094`). Did anyone contest your zone, or yours theirs? Was it a race to arrive first? Should the bots go for the other team's zone (decision 92.3)?
- **Only a team alone scores.** Should every team with ships in a zone score instead (decision 81.3)?

**E2, informs: Fyrklövern or Vågskålen, `två lag`, `Skepp 8`, `först till 60 poäng`, `3 min`.**
- **Does 60 feel right?** Among bots, on Fyrklövern the stronger team reaches 60 in the last minute or the time decides; on Vågskålen hardly anyone holds a zone alone, and the time decides with few points. Too long, too short? Does a draw at the time feel fair? Which limit and length would you choose (decision 94.1) (T7)?
- **A dry ship in a zone** (T6): a ship sitting in the zone on an empty tank is brought back to its start after 2 s, and so leaves the zone. Right?

```
E1 Håll zonen, Månkarusellen:  seats: 1 …  2 …  3 …  4 …
   ended: (limit / time) at … s, score …   contested a zone: (yes / no)     faults: …
   understood: …   fun: …   fair: …
E2 …: score …   notes: …
```

**Now answer questions 1, 2 and 3.**

## 3. Two long matches on Brunnarna (25 min, informs)

The flight-lab judge asked for these (`0090`, H1). Before the gate's fixes, ships in a long team match ran their tanks dry and sat stranded: in ten-minute Samlarkamp matches 47 of 48 bots ran dry, and no one scored after about four minutes. **The fix:** a ship that sits landed on an empty tank for 2 s, or has had an empty tank for 10 s, landed or not, comes back at its team's start point, full. What it carried (a flag, crystals, the ball on its tether) it leaves where it was. **Nothing on the screen says why it came back,** and it makes no sound.

**Both matches: Brunnarna, four people, `Skepp 8`, `flest poäng`, `10 min`.** First Samlarkamp, then Erövra flaggan. Burn the afterburner freely: the point is to see what an empty tank does.

**Look for** (T6, T24):
- Did anyone run dry? `Bränsle` on the display shows the tank.
- When a ship came back without being shot: did its person notice, and understand why? Did it feel fair?
- **A flag carrier at its own base,** waiting for its own flag to come home, may sit landed and dry. After 2 s it drops the flag there, comes back at a start point of its base, and can take the flag again at once (`0090`, N11). If you see it: does it look like a fault?
- Did people burn their tanks as the bots do, or did the fuel never matter?
- Was there still something to play for after five minutes?

```
Samlarkamp, 10 min: score …   dry returns seen: …   noticed why: …   notes: …
Erövra flaggan, 10 min: score …   dry returns seen: …   the carrier's quick return seen: (yes / no)   notes: …
```

## 4. One person and three bots (10 min, optional)

The analyst found the setup's default team for one person favoured (`0092`, N5). **Setting up:** `Spelare 1` you, `Spelare 2` `ingen`, `Skepp 4`, `två lag`. The free places are then Ada (blue), Bruno (red, your teammate) and Cleo (blue). Ada is the most aggressive of the eight, Cleo the most cautious. Among bots, a neutral pilot in your place won 83–91 % of Strid with Bruno beside it.

Play **Strid on Dubbelstjärnan** and **Erövra flaggan on Brunnarna**, `först till 3 poäng`, `3 min`.
- Did your side feel stronger? Too easy (T14)?
- Did you notice Cleo hanging back?
- Did Bruno help you, or get in the way?
- **Sixteen ships (optional, 3 min):** Strid on Fyrklövern with `Skepp 16`. The free places then carry all eight names, and then "Ada 2", "Bruno 2" and on. Do the names read well in the results (T12)? Do the table's kills agree with the score, also when a kill comes in the last two seconds (image review, N17)?

```
Strid, Dubbelstjärnan: won? …   too easy: (yes / no)   Cleo: …   Bruno: …
Erövra flaggan, Brunnarna: won? …   notes: …
```

## 5. Duels: the named bots, the classes, Bastionerna's shelters (25 min, optional)

**Setting up a duel:** `Spela`, `Läge` `Duell`. `Bana` starts at Tvillingarna; Right three times is Gruvan, four times Bastionerna. A seat set to a bot shows its name and level: `bot Bruno, medel` on `Spelare 2`, `bot Cleo, medel` on `Spelare 3`. Press Right on the seat's row past `människa` and the profiles to reach the bot levels; `ingen` comes after `svår`.

**A. Cleo and Bruno (10 min).** You on `Spelare 1`, one bot at `medel`, `Serie` at `en match`. Play Cleo (`Spelare 2` `ingen`, `Spelare 3` `bot Cleo, medel`), then Bruno (`Spelare 2` `bot Bruno, medel`, `Spelare 3` `ingen`), each on Tvillingarna and on Gruvan.
- Cleo now backs off to a clear place and fights from there (`0092`). Among bots, 35–39 of her 40 duels at each level still ran to the clock. **Does she read as careful, or as shy?** Does she fly into walls or planets (T13)?
- Do the bots feel like characters? Is a cautious bot fun, or only annoying?
- Bombs: the bots now drop a bomb only when they are outside its blast, a quarter to a third as many as before. Do they still feel dangerous (decision 92.6)?

**B. The classes, person against person (10 min).** Two of you, both seats `människa`, on Tvillingarna, `Serie` `först till 3`. Play **Scout against Defender**, then **Scout against Fighter**, then any pair you like. Change seats between series.
- The Scout now has 80 hull and 50 shield and a stronger engine (2 150; it accelerates about 234 e/s² as a match starts, against the Fighter's 169). **Does it feel quick and worth choosing, simply fragile, or too strong** (T1)?
- The Defender has 210 hull and turns at 160°/s. **Tough enough for its slowness?**
- **This is also data for decision 93.1** (whether the plan's 35–65 % band must hold beyond the neutral bot; option (c) is "the play test, people against people"). Write the score of each series (T26).

**C. Bastionerna's shelters, and the pulse (5 min).** Bastionerna has four shelters where no weapon fires. The pulse used to fire there; it should not now (`0090`, B1). Two people, one in `jagare, sköldstöt`.
- Sit in a shelter and press `Förmåga` with the other ship close: nothing should happen. Do the shelters feel safe (T15)?
- Outside, pulse with the other ship on the far side of a thin wall. **The pulse pushes through a wall of any thickness**, as every pressure wave has since W4 (`0090`, N9). Does that feel wrong (T3)?

```
Cleo, Tvillingarna: won? …  Gruvan: …   careful or shy: …
Bruno, Tvillingarna: …  Gruvan: …
Class series (A v B: wins A–B): Scout v Defender …   Scout v Fighter …   other …
Shelters: pulse in a shelter did: …   pulse through a wall: …
```

## 6. The mother ship: Belägringen (15 min, optional)

Belägringen is the twelfth mission of Stjärnvägen, opened by Tjuven. It takes one player.

**Open it.** If Tjuven is not won on the player without a profile, use the tester's progress file, as in W7: leave the game (`Avsluta`), then in a terminal in the folder `fysix2`:

```
mkdir -p ~/.fysix2
[ -f ~/.fysix2/framsteg.json ] && cp ~/.fysix2/framsteg.json ~/.fysix2/framsteg-fore-w8.json
cp tools/playtest/framsteg-alla-oppna.json ~/.fysix2/framsteg.json
```

Start the game again with the command of part 1. When you are done, put your own back with the game closed: `mv ~/.fysix2/framsteg-fore-w8.json ~/.fysix2/framsteg.json`, or `rm ~/.fysix2/framsteg.json` if you had none.

**Start it.** `Spela`; `Läge` Right four times from `Duell`: `Uppdrag`. Go Down once to `Uppdrag` (it says `Övningen`) and press Left once: `Belägringen`. `Spelare 1` must say `människa`. `Starta`, read the briefing, Enter.

**The mission (from its files).** The mother ship Härskaren follows a path toward the station in the east; if it gets there, the mission is lost. Required, in this order: the shield generator, the port stern turret, the engine before Härskaren reaches the station, and last the core. The hangar is optional. **If the core goes before the turret and the engine, it takes them with it, and the mission is lost** (`för tidigt`). **The texts follow what is knocked out** (`0094`): after the turret first, `Tornet är tyst. Motorn sitter i aktern: …` sends you to the engine, then `Motorn är utslagen och Härskaren står still. …` to the core; after the engine first, `Motorn är utslagen. Slå ut aktertornet på babordssidan, ovanifrån, innan kärnan: går kärnan först är uppdraget förlorat.` (`motor först`) sends you to the turret, then `Tornet är tyst, och motorn är redan utslagen. …` (`torn sist`) to the core. 300 s, three lives, the Fighter with the afterburner and four bombs. The turrets reach 450 e. The hangar launches up to four fighters, one at a time, from 20 s after it first sees you. The planet the level had is gone (`0091`).

**Look for** (T16):
- **Does it feel large and slow?** Is knocking it out part by part fun?
- **The parts:** each standing part is drawn by its kind and brighter the more hull it has left; a lost one as a faint ring with a cross. Can you read which part is lost while smoke is on it? Do the display's three lines (`Härskaren: sköld …`, `Kärna … %, motor … %`, `Torn …/4, skrov …/12, hangar …`) help?
- **The camera** zooms out to show the whole ship once you are within 1 200 e of its nearest part. Help or jolt?
- **The words:** the texts say `babord`, `akter`, `ovanifrån`. Understood?
- **Fair?** Too easy, about right, too hard? Is there more than one way to win? Are its turrets and fighters a threat? If you take the hangar first you meet no fighters: then too easy (decision 84.5)?
- **The engine first** (the goal `Slå ut motorn innan Härskaren når stationen` invites it). Take the engine before the aft turret once. Did the text `Motorn är utslagen. Slå ut aktertornet …` (`motor först`) come, and did you read it in time to go for the turret rather than the core? Then, after the turret, did `Tornet är tyst, och motorn är redan utslagen. …` send you to the core? Before `0094` the text after the engine sent you to the core whatever stood, and following it lost the mission.
- **Try the wrong order once,** with time to spare: the core before the turret. The results then say the mission was lost, `för tidigt`, while the list of goals shows the turret and the engine ticked. Is it clear why you lost?
- **Pinned inside the bow** (`0090`, N1): if the mother ship pushes you against a wall or a planet, your ship may end inside its bow, where it is not hurt and shoots the bow at once. If it happens: acceptable?

```
Belägringen: tries …  won: …  stars …  (Stjärnor …   tid … s, bränsle …, skada …)
order tried: …   motor först seen and followed: (yes / no / not flown)   för tidigt understood: …   camera: …   fun (1-5): …
```

## 7. A mission together: Samlaren by two, three and four (15 min, optional)

Of the twelve missions, only Samlaren takes more than one player: its level, Kristallringen, has four start points. The others take one.

**Start it.** `Uppdrag`, then on the row `Uppdrag` press Right seven times from `Övningen`: `Samlaren` (open after Bärgning, or with the tester's file of part 6). The row **`Antal spelare`** chooses how many seats fly it together, 1 to 4. Set it to 2, and make `Spelare 2` `människa`. Each seat flies with its own keys. Later 3 and 4.

**The mission (from its files).** Bring six crystals from a ring close to the gas giant Dimjätten home to the base. Fly in orbit, not straight in: near the ring the giant pulls harder than the engine. The Fighter with the brake, three lives each, 150 s. **"The player" means any of you:** a crystal held by one counts for all, and the stars' fuel and damage are your sums, against limits times the number of players. **A ship lost with crystals on board loses the mission for everyone; an empty one costs its own life** (`0091`). Progress is saved for `Spelare 1`'s profile only.

**Look for** (T17):
- Fun and fair together? How did it feel that one of you could end it for all?
- The screen is shared while you are close and splits when you part. Does that work for a mission?
- Did the row `Antal spelare` read clearly? Do the mission's texts fit each pane with three and four (image review, N12)?

```
Samlaren by 2: won …  stars …   by 3: …   by 4: …   lost by a loaded ship: …   notes: …
```

*Extra, one person (5 min):* **Snålskjuts** (Right twice from `Övningen`). After the gate's fix, a ship that leaves the giant's pull just under 450 is told `Ute ur Jättens drag i under 450. Gasa i färdriktningen …` and may still top up to 450 within six seconds (`0091`, D6). Did you top up in time (T25)?

## 8. The ranking and a tournament (30 min, optional)

**The ranking.** After the team matches of part 2 played with profiles, open `Profiler`, then `Ranglista` (the row after `Ny profil`). It shows a line with the rule (`Betyget räknas som Elo: alla börjar på 1000, …`) and each profile with its rating, matches, won, drawn and lost. Each profile's own page has `Ranglista: plats … av …   Betyg …`, or `Ranglista: inte rankad än`. Only matches between profiles on different teams count; matches against bots alone, and guests, do not.
- Do the numbers mean something to you? Does the order match who you think is best (T18)?

**A tournament of four.** Main menu, `Turnering`. With no tournament saved it opens the page `Ny turnering`: `Bana`, `Regler`, `Botarnas nivå`, and `Deltagare 1` to `Deltagare 8`. Each entrant row cycles `ingen`, `gäst`, the profiles, and the named bots (`Ada (bot)` …). Set your four profiles, then `Starta turneringen`. Everyone meets everyone once: six duels, each one match, in the Fighter with the afterburner. Win 3 points, draw 1.
- **Keys:** the entrant named first in `Match … av …: … mot …` flies with player 1's keys (the arrows), the other with player 2's (WASD), profiles' own keys or not. Move between the keyboard halves.
- After two matches, choose `Till menyn, turneringen sparas`, leave the game, start it again, and choose `Turnering`: the table should stand where it was. Then play on to the end, and choose `Avsluta turneringen`.
- **Look for** (T19): Did it work in practice? Was it clear who flies with which keys? Is one level for every match enough (decision 82.4)? Would a tournament of eight, 28 matches, work on one keyboard?
- *Extra:* set up a new tournament with all eight rows filled (bots too) to see the table of eight, play one match, then `Avbryt turneringen`.

```
Ranking after part 2: (names and ratings) …   meaningful: …
Tournament: winner …   resumed after a restart: (yes / no)   keys clear: …   notes: …
```

## 9. Atmospheres, in the editor (10 min, optional)

**No shipped level has an atmosphere** (read in the level files). A body gets one only in the editor.

1. Main menu, `Editor` (Down three times). Choose Tvillingarna's line in the list of files and click `Öppna`.
2. Choose the western planet: press V (`Välj`) and click it. In its panel, tick **`Atmosfär`**. It gets the editor's default shell, 40 e high with `Luftmotstånd` 0.6. Set **`Atmosfärens höjd`** to 300 and press Enter, so that the shell is easy to fly through. The canvas should draw a faint pale disc round the planet.
3. Press F5 (`Provspela`), or click `Provspela`, and fly through the shell, in and out, fast and slow. If the editor will not test play this level, type a name in the field by `Spara som egen`, click it, and play a duel on it: it is offered as `… (egen)` under `Bana`. **Do not use `Spara`** on a shipped level.
4. Then set `Luftmotstånd` to 10, the most allowed, and try to fly out of the shell from its floor.

**Look for** (T20):
- Does the faint shell read as air at a glance, and against the stars?
- At 0.6: does it feel like air, or like glue?
- At 10: the flight-lab judge measured 17.8 s at full thrust for a Fighter to leave a 200 e shell over a strong planet (`0090`, N7). Is that a trap a level builder should be warned of?

When done, leave the editor without saving: Ctrl+N twice gives a new level and drops the changes.

```
Air read as air: …   0.6 feels: (air / glue / nothing)   10 feels: …   warn in the editor: (yes / no)
```

## 10. Questions

**The check.** Answer these first. Questions 1–3 decide it.

1. **Each mode played by four.** For each mode: the counted match's level, its score, and how it ended (limit or time). (Strid: … / Erövra flaggan: … / Samlarkamp: … / Boll: … / Håll zonen: …) Were all four seats people in each? (yes / no: which)
2. **Faults.** Did anything break a counted match: the game froze or closed, a seat's controls did not work, a ship got stuck so that its person could not play on, or a match did not end at its time? (none / yes: which match, what, and what you had just done)
3. **Understood.** For each mode, how many of the four knew, by the end of the counted match, what to do to score? (Strid …/4, Erövra flaggan …/4, Samlarkamp …/4, Boll …/4, Håll zonen …/4)

**Informs.**

4. **Fun.** For each mode, each person: 1 (never again) to 5 (again right now).
5. **Fair.** For each mode: (fair / one side favoured: which, and why / cannot say)
6. **The classes.** Each person's favourite class, and the one they liked least. Is any class a must or a trap?
7. **The bots.** As teammates: (helped / no difference / in the way). As opponents: (too weak / about right / too strong).
8. **The defaults.** For each mode, the limit and length you would choose. (Today: `först till 3 poäng` in Strid, Erövra flaggan and Boll, `först till 20 poäng` in Samlarkamp, `först till 60 poäng` in Håll zonen; `3 min` in all)
9. **Open question.** What one thing would you change first?

**The checks.** Answer the ones whose part you did. Each names where its question comes from.

- **T1 The classes' feel** (A, B, part 5 B; `0080`, `0090` N5, `0093`). Does each class feel different to fly, and is each worth choosing in a team mode, beside the bots' Fighters? Is the Scout, at 80 hull, 50 shield and its stronger engine, quick and worth it, fragile, or too strong? Is the Defender, at 210 hull, tough enough for its slowness?
- **T2 The new weapons** (A; `0080`, image review N1 4). Do the spreader's fan, the missile's turn and fall, the rocket's blast and the laser's beam read on screen? Is each fun? Could you lead a missile round a planet, as the lab shows a bot's missile losing sight of its target behind one?
- **T3 The jump and the pulse** (A, D, part 5 C; `0080`, `0090` N3 and N9, architecture review N6). Worth their equipment slot? Is a jump that ends in a hard landing fair? Is a jump that snaps the ball's tether a rule or a fault? Does a pulse through a wall feel wrong?
- **T4 Telling ships and teams apart** (A, C; image review N1–N3, `0081`). Could you tell the Scout from the Fighter and see the Defender's heading at play zoom? Your teammates at a glance? The free places' bots, drawn as the computer's ships with a team ring: enough? Your team's base from the white one?
- **T5 The shared camera** (A, B, C, D; `0089`, image review round 2, 1 and 2). When a ship neared a display or the radar, the view zoomed out (and on Brunnarna rose): help or jolt? Was the radar's fading over a crystal or the ball enough? Then answer decision 89.1.
- **T6 Coming back dry** (part 3, E2; `0090` H1 and N11). Did a ship come back after running dry? Did its person notice why? Fair? Did a flag carrier's quick return at its own base look like a fault? Should a sign or a sound say why?
- **T7 Limits and lengths** (B, C, E; telemetry questions 2 and 4, `0092` question 3, `0094`, image review N4). Do first to 20 in Samlarkamp and first to 60 in Håll zonen feel like matches, not over in seconds? Did Erövra flaggan or Boll leave long stretches with nothing to do? Did the first capture or goal decide the match? On Månkarusellen's Håll zonen, did each team just hold its own zone?
- **T8 Erövra flaggan** (B; `0081`, `0085`, `0092`, image review N19). Could you follow the flag at home, taken, carried, dropped and returned? Return by touch: right? Did the matches feel alive on Dubbelstjärnan and Vågskålen? A bot settling onto a planet to return a flag: pilot or glitch? A cautious bot turning away from a carrier: character or weak teammate? Should a grudge ever beat a flag carrier?
- **T9 Boll** (D; `0090` N2, `0092` D5, level review). Could you lift the ball off Brunnarna's floor? Was your match goalless, or nearly? Does the tether break too easily?
- **T10 Samlarkamp** (C; `0081`, `0090` N4). Is three at most, with crystals back at once, the game? Did a loaded Bomber get stuck on Vågskålen's planet, and did you find the way out?
- **T11 Håll zonen** (E; `0081`, `0092` D1, `0094`). Could you keep pace with a moon's zone? Did the ring's fill show who held it? Did anyone contest a zone, or did each team hold its own on Månkarusellen? Only a team alone scores: right?
- **T12 Strid** (A, part 4; `0081`, `0085`, image review N17 and N18). Should a ship lost on its own cost a point? With sixteen: do the names and their numbers read well in the results? Do the kills agree with the score? Are the level's walls behind the results' text in the way?
- **T13 The bots as characters** (part 5 A; `0082`, `0092` question 2, telemetry question 1). Cleo: careful or shy? Do the bots feel like characters? A cautious bot: fun or annoying? Bombs: still dangerous?
- **T14 The default team for one** (part 4; `0092` N5, telemetry question 5). Too easy with Bruno beside you?
- **T15 The shelters** (part 5 C; `0090` B1). Do Bastionerna's shelters feel safe?
- **T16 The mother ship** (part 6; `0084`, `0090` N1, `0091`, `0094`, image review N22, level review). Large and slow? Parts readable under smoke? The display's lines? The camera's zoom-out? Fair, and more than one way? A threat? After the engine first, did `motor först` send you to the turret in time? `för tidigt` understood, beside the turret and engine goals still ticked? Poorer without its planet? `babord`, `akter`, `ovanifrån` understood? Pinned inside the bow?
- **T17 Samlaren together** (part 7; `0086`, `0091`, image review N12). Fun and fair? One ship able to end it for all? The shared and split screen in a mission? The row `Antal spelare`? The texts in each pane?
- **T18 The ranking** (part 8; `0082`). Do the numbers mean something?
- **T19 The tournament** (part 8; `0082`, image review round 2, 7). Set up, played, left, resumed and finished without trouble? The keys clear? Eight on one keyboard?
- **T20 Air** (part 9; `0086`, `0090` N7, image review N7). Does the shell read as air? Does 0.6 feel like air or glue? Should the editor warn of dense air?
- **T21 Sounds** (all parts; `0080` question 7, `0084`, architecture review N8). Every new weapon sounds as the cannon. The pulse sounds as a small explosion. The jump, a capture, a goal, a crystal brought home, a dry return, a zone taken and the mother ship's parts have no sound of their own. Which did you miss?
- **T22 Menus and words** (all parts; image review round 2, 7, `0091` N3–N5). Was each team setup's rows clear, `Lag` and `alla mot alla` included? Was the results' title right? Did the level's description under the setup match the level as you saw it?
- **T23 Gamepads** (part 1; `0095`, "What a person must check with a real gamepad"). (1) Did every row of `Styrning, spelare 3` and `4` name a control, with names that match your pad? (2) Did `Tangenttestare` show A, X, LB, LT and the stick held at once? (3) Did each action work on a pad: A and RB, B and LB, X, LT in Boll, Back for the map, the d-pad zoom, Y, and the stick's press for the turn against the motion? (4) Start pauses and Back does not? (5) Did the stick's press come or turn the ship by mistake? Was LT easy to find in Boll? Which buttons would you choose? Pads used (make): …
- **T24 Fuel** (part 3; level review). Did people burn their tanks in a match as the bots do?
- **T25 Snålskjuts' top-up** (part 7, extra; `0091` D6). Did you top up in time after `Ute ur Jättens drag i under 450 …`?
- **T26 Class series, people against people** (part 5 B; `0093`). The score of each series, by class pair.

## 11. Where each reviewer's and decision note's question is met

| From | The question | Where | Answer under |
|---|---|---|---|
| `0080`, "What only a person can judge" | Each class different and worth it; the new weapons fun; a missile led round a planet; the beam and darts readable; the jump and pulse worth their slot | 2 A; 5 B | T1, T2, T3 |
| `0081` | The free places' bots in the computer's look, with a team ring: enough? | 2 A | T4 |
| `0082` | Bots as characters; a cautious bot fun or annoying; the ranking's numbers; a tournament of eight on one keyboard | 5 A; 8 | T13, T18, T19 |
| `0083` | Scout, Bomber, Defender worth choosing beside the free places' Fighters; the classes keep the modes fair | 2 (the rotation) | T1, question 5, 6 |
| `0084`, "What only a person can judge", question 6 | The mother ship large and slow, readable, the camera, Belägringen fair, the turrets and drones a threat | 6 | T16 |
| `0085` | Sixteen names in the results; a cautious bot and a flag carrier; a grudge against a carrier | 2 B; 4 | T8, T12 |
| `0086` | Samlaren together; the split screen in a mission; the shell as air; 0.6 air or glue; the players' row | 7; 9 | T17, T20 |
| `0089`, D1 | The extra zoom-out and the raised picture; the radar's fading | 2 A–D | T5, decision 89.1 |
| `0090` H1, N11, N2, N3, N4, N1, N7, N9, B1, N5 | Dry returns fair and understood; the 10-minute matches on Brunnarna; the ball's tether; the jump's landing; the loaded Bomber; pinned in the bow; dense air; the pulse through walls; the shelters; the Scout's engine | 3; 2 C, D, E; 5 B, C; 6; 9 | T1, T3, T6, T9, T10, T15, T16, T20 |
| `0091`, "What only a person can judge" | `sakta` topped up in time; Samlaren with one able to end it; `för tidigt` understood; Belägringen without its planet; the new descriptions match the levels | 6; 7; 2 | T16, T17, T22, T25 |
| `0092`, questions 2–6, "What only a person can judge" | Cleo careful or shy; Håll zonen on Månkarusellen; Boll and Erövra flaggan alive; the default team too easy; bombs; a ship lifting the ball or settling on a planet: pilot or glitch | 2 B, D, E; 4; 5 A | T7, T8, T9, T11, T13, T14 |
| `0093`, "What only a person can judge", question 1 | The Scout quick or fragile; the Defender tough enough; the classes fun; data for the band per personality | 2; 5 B | T1, T26, decision 93.1 |
| `0094`, "What only a person can judge" | `motor först` read in time; a lost run with the turret and engine ticked understood; first to 20 and first to 60 feel like matches; a draw at the time fair | 6; 2 C, E | T7, T11, T16, decision 94.1 |
| `0095`, "What a person must check with a real gamepad" | The controls menu's names; the key tester; every action on a pad; Start pauses, Back does not; the stick's press, LT in Boll, other buttons | 1; 2 D | T23, decision 95.1 |
| Telemetry (`telemetri.md`, section 8) | 1 Cleo; 2 Håll zonen on Månkarusellen; 3 the classes in a Strid of four and Scout v Defender; 4 limits and lengths; 5 bot teammates | 5 A; 2 E; 2 A, 5 B; 2 B–E; 4 | T13, T11, T1, T7, T14 |
| Image review, round 1 (`bilder.md`) and round 2 (`bilder-runda-2.md`), "What a person must check in play" | The camera; the radar fading; the flag's objects; the mother ship under fire; the team results; the editor's W8 objects; the menus; the classes at play zoom; the teams' colours; the bases; a zone held; Samlaren by three and four; the shell of air | 2; 6; 7; 8; 9 | T4, T5, T8, T11, T12, T16, T17, T19, T20, T22 |
| Flight-lab judge (`flyglabb.md`, `flyglabb-runda-2.md`) | The 10-minute matches on Brunnarna; N1–N4, N7 and N11 | 3; 2 C, D; 6; 9 | T3, T6, T9, T10, T16, T20 |
| Architecture review (`arkitektur.md`, "For the human check") | A jump snapping a tether, a home flag stopping a laser: rule or bug? Captures, goals and pulses: a sound or a flash? Bots with personalities keeping the modes fair | 2 B, D; all | T3, T8, T21, question 5 |
| Level review (`banor.md`) | Do people burn a tank as bots do; drag a ball off a planet; fly Samlaren together; understand `babord`, `akter`, `ovanifrån`; read the mother ship | 3; 2 D; 7; 6 | T24, T9, T17, T16 |

The image review's point about the editor (placing every W8 object and using the keys 2 to 7, `editor.help`: `2 flagga  3 boll  4 kristall  5 bas  6 håll-zon  7 moderskepp`) is not a step of this protocol beyond the air of part 9. If you want it, place one of each on a new level and say whether you could see what was chosen.

## 12. Decisions you can give at any time

These are the questions the decision notes put to you, the customer, rather than to the play. None stops the build. Answer any by its number; leave out the rest. A number is the note's and the question's: 80.3 is `0080`, question 3.

| No. | The question, in short |
|---|---|
| 80.1 | The classes' hull, shield and engines were moved from chapter 3's table for balance (`0093` moved them again: Scout 80/50, Bomber 165/70, Defender 210/85, against the table's 60/20, 160/60, 300/125). Keep the table's character and find balance elsewhere, or accept? (Also 93.2.) |
| 80.2 | The table's lengths read as collision diameters, the Defender's circle 9.5 to fit Vågbrytaren's start points. Or move the start points? |
| 80.3 | The class decides the weapons (Scout spreader and missile, Fighter cannon and bomb, Bomber rocket and mine, Defender laser and bomb). Or let the player choose? |
| 80.4 | The rocket takes energy, the missile rounds (six). Intended? |
| 80.5 | The jump stops short of walls. Should it pass through a thin one? |
| 80.6 | The pulse needs any shield and hurts within a quarter of its reach. Need a full shield, or hurt more? |
| 80.7 | A jump has no sound. Make one in W9? |
| 81.1 | A dropped flag returns home at a teammate's touch. Or must it be carried home? |
| 81.2 | Strid: should a ship lost to a wall, a body or its own shot cost its team a point? |
| 81.3 | Håll zonen: only a team alone in a zone scores. Or every team with ships in it? |
| 81.4 | Samlarkamp: three at most, and a crystal brought home stands at its place again at once. The game you want? |
| 81.5 | The team balance proof: 400 matches a level and mode, shares within 45–55 % (about ±5 points of precision). The proof the plan means? |
| 81.6 | The free places' bots fly at medium. A row to choose their level? |
| 82.1 | The ranking is Elo, start 1000, step 32, between profiles only. Should matches against bots count, at fixed ratings per level? |
| 82.2 | A match of three or four that a bot or a third player wins counts the losing profiles as drawn with each other. Or should the one who lasted longer win? |
| 82.3 | A tournament uses the settings' players 1 and 2 keys, not the profiles'. Right for how you play? |
| 82.4 | A tournament is one level and one rule set. Should each round go to the next level? |
| 82.5 | The named bots sit in a fixed order (Ada, Bruno, Cleo, Dag). Should a player choose which bot sits where? |
| 82.6 | A grudge lasts until avenged, within one match. The whole match, or across a series or tournament? |
| 84.1 | The core cannot be hurt while a shield generator stands. Or should the generator protect every part alike? |
| 84.2 | What each part's loss does, the hangar as a sixth kind of part, the engine's loss stopping its turning too? |
| 84.3 | The mother ship is not moved by gravity, waves, shots or collisions. Should a heavy blow or a planet move it? |
| 84.4 | The camera's fighting distance is a fixed 1 200 e. Or the reach of its weapons, or of the player's? |
| 84.5 | Taking the hangar first meets no fighters. Too easy; more fighters, or a better covered hangar? |
| 84.7 | The shipped carrier departs from chapter 3's mother-ship row (mass 4 000 against 5 000 or more, 8 e/s² against 20, 8°/s against 30, one shield against one per part). Change the carrier or the row? |
| 84.8 | A turret with the spreader fires one shot, not the fan. Fire the fan? |
| 86.1 | Which missions should be for several players? Today only Samlaren. |
| 86.2 | "The player" means any of the players. Should a mission be able to ask for all of them (mission format 2)? |
| 86.3 | Each player has their own lives. Or share the mission's? |
| 86.4 | Stars: the players' sums against limits times the number of players. Or each player against the mission's own limits? |
| 86.5 | A mission won together counts for the first seat's profile only. Every profile that flew it? |
| 86.6 | The atmosphere's drag is the same at every height. Thin it out toward the top? |
| 86.7 | FX_R06.12 (laser only, one hit destroys), not built. A cheaper form, or later? |
| 89.1 | The shared camera keeps the mode's objects clear of the displays and radar by zooming out and raising the picture (the builder's choice). Keep it, or (1) let the radar step aside or fade, (2) split the screen in the team modes when people are on different teams, (3) make the interface smaller, or (4) something else? |
| 90.1 | Running dry in the team modes: the rule brings a dry ship back. Also, or instead: unlimited fuel on the five team levels, or a pad at each base? And is a dry ship in Håll zonen rightly taken out of the zone after 2 s? |
| 90.2 | Should a wall stop a pressure wave: the pulse's, or every one's? (N9) |
| 90.3 | Should a sign or a sound say why a ship came back dry? (N11) |
| 90.4 | Should the game tell a carrier it is too heavy to lift, or should the carry limit or the Bomber change? (N4) |
| 90.5 | Should the editor warn of a dense atmosphere, or cap the drag lower? (N7) |
| 91.1 | Samlaren together: a loaded ship lost ends the mission for all. Or should its crystals go back to the ring and the ship lose only its life? |
| 91.2 | Belägringen without its planet: give the level a body whose shelter is real? (Needs flights by a person.) |
| 92.3 | Håll zonen on Månkarusellen: which limit and length, and should bots contest the other team's zone? |
| 92.5 | The default team for one person (you and Bruno against Ada and Cleo) wins 83–91 % of Strid among bots. Change who plays whom? |
| 92.6 | The bots now drop far fewer bombs. Right? |
| 93.1 | **The class balance band.** The plan's "Dueller mellan skeppsklasser ligger inom 35–65 %" is now proven for the neutral bot, Dag, only (the builder's reading). Must it also hold for every named personality, (b) by class tactics under their traits in a later round, or (c) judged by this play test, people against people? 18 of the 48 personality pairs lie outside today; the aggressive Ada's and Frej's Scouts lose nearly every duel. |
| 93.2 | The three retuned classes move toward chapter 3's table but stay far from it. Acceptable, with 80.1? |
| 94.1 | **Each team mode's limits** (the builder's choice from bot matches): Samlarkamp offers most points, 10, 20 or 30, default 20; Håll zonen most points, 30, 60 or 100, default 60; Strid, Erövra flaggan and Boll most points, 3, 5 or 10, default 3. Keep? Should Samlarkamp rather default to the most points, as FX_R09.01.07 words it ("flest kristaller hemburna")? Should Strid at four against four, over in about 35 s at first to 3, default higher? |
| 94.2 | Håll zonen on Månkarusellen, where each team holds its own zone and a limit does not help: the same as 92.3. |
| 95.1 | **The gamepad's layout** (the builder's choice): X the second weapon, LT the tether, pressing the left stick at rest the turn against the motion, the d-pad the zoom steps, Back the map, Start pause and back. Keep, or other buttons? Choosing the buttons in the settings is FX_R02.05's remaining part, planned for W9. |

## 13. What only a person can judge

Said once, plainly. I have not started the game. Nothing in this protocol was seen, heard or flown by me; every fact was read in the files and code at `f298626`. The decision notes say the same of themselves: the builders flew nothing by hand and heard nothing.

- **Whether the team modes are fun,** alone with bots, and four people together.
- **How the classes feel in the hand:** quick, heavy, fragile, tough. Bots' win shares say nothing of feel.
- **Whether the bots read as characters,** and as good teammates.
- **How anything sounds,** and which missing sound matters.
- **How the camera's moves feel in motion:** zooming out, raising the picture, splitting and joining.
- **Whether a person understands** a dry return, a flag gone home, a tether broken, `för tidigt`, `babord`.
- **Whether four people can play a whole session at one computer,** two on the keyboard and two on gamepads, and whether the pads' layout works in the hand. No gamepad has been pressed by the builders.

## 14. For the builder: what was checked, and findings

**Read, at `cf3bc71` and again at `f298626`, in the read-only copy:** `docs/genomforandeplan.md` (W8); the decision notes `0080`–`0095` (`0094` and `0095` whole, at `f298626`) or by their sections on the game, questions and what a person must judge; the earlier protocols `docs/waves/W6/spelprov.md` and `docs/waves/W7/spelprov.md`; the gate's review reports in the gate's scratch folder (`telemetri.md` section 8, `bilder.md` and `bilder-runda-2.md` "What a person must check in play", `banor.md`, `flyglabb.md`, `flyglabb-runda-2.md`, `arkitektur.md` "For the human check"); `assets/text/sv.json`; `assets/data/settings.json`; the four player ship files; the five team levels' names, modes and descriptions, and every shipped level's `modes`, `fuel`, `motherShips` and bodies' `atmosphere` (by a script); `assets/missions/belagringen.json` and `samlaren.json`; `assets/campaigns/stjarnvagen.json`; `tools/playtest/framsteg-alla-oppna.json`; and in `client-core` and `client-gdx`: `GameFlow` (the main menu's rows, the results' rows, the setup's description), `DuelSetup` (the modes' order, the team rows and their defaults, the seats' defaults and cycling, the teams by place, the free places' names, the loadouts' order), `TournamentMenu`, `SettingsEditor` (the devices), `InputMapper` (at `f298626`: `PAD_LAYOUT` and the menus' Start) and `GdxGamepads` (the gamepad's actions), `DuelSetup.GOALS` and `DEFAULT_GOAL` at `f298626` (the per-mode limits), Belägringen's texts at `f298626`, `FlightFiles` (the recordings' names), `GameData` (the levels' and classes' order).

**Not done:** the game was not started; no Gradle task was run; no image was looked at; no key press or screen word was seen on screen. The menu counts ("Right five times") are worked out from the code's lists, not pressed.

**Findings:**

- **N1. A gamepad drove no second weapon, no tether and no map.** **Brist, fixed** at `f298626` (`docs/adr/0095-gamepads-drive-every-action.md`, commit `810bb00`).
  - *What was found* (at `cf3bc71`): `GdxGamepads.read` read the stick, the right trigger, A/R1, B/L1, Y, A, and Start/Back, and `InputMapper` gave a gamepad player only `FIRE`, `ABILITY` and `ZOOM_FULL`. Players 3 and 4, on gamepads as shipped, could not hook the ball in Boll or fire any class's second weapon (FX_R02.06, FX_R13.10).
  - *What I checked of the fix* (read, at `f298626`): `InputMapper.PAD_LAYOUT` (`client-core/src/main/java/net/force2dev/fysix2/clientcore/api/InputMapper.java:331–346`) maps all twelve actions, and the menus' back button is Start (`:355`). Part 1 now gives this layout, and `0095`'s five checks with a real gamepad are part 1's gamepad check and T23. Not run, and no pad pressed: `0095` says the same of itself.
- **N2. A team match's recording is saved as a duel's.** **Notering.**
  - *What:* `FlightFiles.prefix` and its log line (`client-core/src/main/java/net/force2dev/fysix2/clientcore/api/FlightFiles.java:74–80`, `:97–103`) name every mode but the race, the Waves and the mission `duell-`, and log `Duellen sparad i …`. Its Javadoc says so.
  - *Why it matters:* whoever reads this playtest's recordings and log must look inside the files to tell a team match from a duel. The protocol says so.
- **N3. Only Samlaren can be flown together, and no shipped level has an atmosphere.** **Notering.**
  - *What:* of the twelve missions only Kristallringen, Samlaren's level, has more than one start point (`0086`, `0091`). No shipped level's body has an `atmosphere` (a script over `assets/levels/*.json`).
  - *Why it matters:* "missions played together" and "atmospheres" can each be met only in one place: Samlaren, and a body given air in the editor. `0086` says both.
- **N4. The default `Skepp 4` leaves no free places for four people.** **Notering.** With all four seats people, no bot flies until `Skepp` is raised (`DuelSetup`, `shipCount = 4`). Not a fault; part 2 sets `Skepp 8` where bots are wanted.
- **N5. The teams follow the seats' order.** **Notering.** In two teams, seats 1 and 3 are red and 2 and 4 blue (`DuelSetup.teamOf`). There is no choice of teams in the setup, so two people sharing the keyboard are always opponents. Whether people want to choose teams is for them to say (question 9).

## 15. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W8/spelprov-anteckningar.md`.

```
Date:              Build (commit):              Computer, screen, window size:
The four people (names or initials):            Controls: which seats on gamepads, and which pads (make):
Reading of "every mode" (the five team modes, or with missions together):

Counted matches (mode, level, seats with person and class, ended by, score, faults):
  A1 Strid:
  B1 Erövra flaggan:
  C1 Samlarkamp:
  D1 Boll:
  E1 Håll zonen:
1:
2:
3:   Strid …/4   Erövra flaggan …/4   Samlarkamp …/4   Boll …/4   Håll zonen …/4
4:   (mode: four numbers)
5:
6:
7:
8:
9:
T1:      T2:      T3:      T4:      T5:      T6:
T7:      T8:      T9:      T10:     T11:     T12:
T13:     T14:     T15:     T16:     T17:     T18:
T19:     T20:     T21:     T22:     T23:     T24:
T25:     T26:
Second matches and optional parts, one line each:

Decisions (the number, then the answer; leave out what you do not want to answer):
  89.1:    90.1:    93.1:
  others:
Anything else:
```

## 16. Signature

This is the human check for W8 in `docs/genomforandeplan.md`: *Fyra personer spelar varje läge.*

**Not signed.** Nothing in this protocol is approved.

```
Answered and signed by the customer: ______________________________

Date: ______________     Answers given in: (the chat / spelprov-anteckningar.md)
```

Only you sign. The gate report (`/vaggrind W8`) has the same line. If you answer in the chat, the builder copies your words into both places, as `docs/adr/0009` says, and tells you where.
