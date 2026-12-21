# Playtest W6: bots and Waves

You play alone. A second person may join the Waves in part 3. The core takes 30 minutes, and it is all the gate needs from you. The rest takes about 35 minutes more and is optional.

**All of it is optional.** The build goes on either way (`docs/adr/0037`). Anything you do not answer stays unconfirmed until you do. Answer in the chat whenever you like, for example "1: won 2 of 3, 2: it won 1 of 3, 3: fair". Or write in `docs/waves/W6/spelprov-anteckningar.md`. A form to copy is in section 12, and the signature line is in section 13.

Written 2026-12-02 for commit `fa526c3` on branch `w6`. You will play after W9. So first ask the builder to check the key presses and on-screen words below against that build, and to say what W7–W9 changed in the bots (F8).

| Part | Time | Who | |
|---|---|---|---|
| 1 Start | 2 min | | |
| 2 **The core:** the easy bot and the hard bot | 25 min | you alone | **decides the gate** |
| 3 Waves on Vågbrytaren | 12 min | you; a second person may join | informs |
| 4 Three bots and you | 5 min | you | optional |
| 5 W6's objects in a test play | 8 min | you | optional |
| 6 A small Waves level in the editor | 10 min | you | optional |
| 7 Questions | 5 min | | |

**Short version (30 min).** Do parts 1 and 2, then answer questions 1–3. That answers the plan's question. With 12 minutes more, add part 3 and questions 4 and 5.

This protocol does not depend on those of W4 and W5.

## Decided in advance

- **Questions 1, 2 and 3 decide the check, and nothing else does.** They are the plan's human check for W6 (`docs/genomforandeplan.md`, W6): *"Känns botarna rättvisa? Går det att vinna mot den lätta och förlora mot den svåra?"*
- **The check is passed if all three of these hold:**
  1. **The easy bot can be beaten.** Of three counted matches against `bot, lätt`, you win at least one.
  2. **The hard bot can beat you.** Of three counted matches against `bot, svår`, it wins at least one, while you play to win.
  3. **The bots feel fair.** You answer question 3 "fair" or "mostly fair".
- **A counted match** is one played as part 2 sets it up: a duel on Tvillingarna under Modern, one match, three lives each, the same ship and load for both.
  - A draw (`Oavgjort`) or a match you stop does not count. Play another of that level, up to five tries per level.
  - If five tries do not give three counted matches, answer with what you have.
- **Why three, and why in turns.** The plan asks whether it can be done, not how often. Three of each keeps the part within 25 minutes. Taking the two levels in turns keeps your warming up from favouring one of them.
- **What a "no" means:**
  - **The easy bot never beaten:** the easy level in `assets/data/bots.json` gets values to try (slower to react, a larger aim error, less eager). You play part 2 again on a later build.
  - **The hard bot never wins:** the same for the hard level, the other way.
  - **"Mostly fair":** passes. What you name becomes fixes.
  - **"Not fair":** the check is not passed. What you name becomes fixes, and you play part 2 again.
- **The rest does not decide the check.** Questions 4–6, the checks T1–T10 and decisions A–M become fixes, values to try or proposed changes to requirements.
  - Three decisions are needed at the gate all the same: D, I and J. Without them, three W6 requirements stay in progress (section 9).
  - Two may change the level format the gate freezes: A and F.
- **No answer stops the build.** The W6 gate is passed only when you have answered questions 1–3 and signed section 13.

## What to note while you play

- **In part 2, for each match:** the bot's level, who won, and roughly how long it took. The bot's level is not on the screen (F3), so keep count yourself.
- **In the Waves:** how far you came, the wave that was hardest, and whether you used the pad.
- **Anything that froze, stuttered or looked wrong:** where it happened and what you had just done.

The log goes to `flygningar/spelprov-w6.log`. Every duel and every Waves match started from the menu is saved in `flygningar/`. Each saved match names each bot's level in its first line, so the playtest leader can check your count. Test plays from the editor are not saved.

**The screen text is in Swedish.** Below, what you see on screen is written `like this`. Distances are in the game's unit e. A fighter is 12 e long.

| On screen | Means |
|---|---|
| `Spela`, `Editor` | Play, Editor (first and third rows of the main menu) |
| `Läge`: `Duell`, `Vågor` | mode: duel, Waves |
| `Bana`, `Regler`, `Serie` (`en match`), `Starta` | level, rules, series (one match), start |
| `Fiender`: `lätta`, `medel`, `svåra` | in the Waves, in place of `Serie`: how hard the computer's ships fly (easy, medium, hard) |
| `Spelare 2`: `människa`, `bot, lätt`, `bot, medel`, `bot, svår`, `ingen` | player 2: a person, the bot at easy, medium or hard, nobody |
| `Spelare 2 (bot)` | the top line of the bot's display. It does not name the level |
| `Liv 3   Mål: sista skepp kvar` | lives; the goal is to be the last ship left |
| `Skyddad 1.5 s` | protected after coming back; the ship blinks |
| `Spelare 1 vann`, `Spelare 2 vann`, `Oavgjort` | the results: you won, the bot won, a draw |
| `Liv 3   Överlev vågorna` | lives; survive the waves |
| `Våg 2 av 6 om 8 s`; `Våg 2 av 6   Fiender kvar 5` | wave 2 of 6 comes in 8 s; wave 2 of 6 is on, 5 enemies left |
| `Våg 2 av 6 är här!   Fiender 5` | wave 2 has come, with 5 enemies (shown for 3 s) |
| `Alla vågor slagna (6)`; `Föll efter 2 av 6 vågor` | the results: every wave beaten; you fell after 2 of 6 waves |
| `Vågor slagna: 2 av 6   Fiender nedskjutna: 9` | waves beaten; enemies shot down |
| `Paus`: `Fortsätt`, `Avbryt matchen`; `Till menyn` | pause: continue, stop the match; to the menu |

## 1. Start (2 min)

1. Make sure the screen is awake and the sound is on.
2. In the folder `fysix2`, run:

   ```
   ./gradlew run 2>&1 | tee flygningar/spelprov-w6.log
   ```

3. In the menus, Up and Down choose a row, Enter picks it, and Esc goes back. In the setup, Left and Right change a row's value. Up from the top row goes to the bottom row.

| | Player 1 | Player 2 |
|---|---|---|
| Turn | Left and Right arrows | A and D |
| Thrust | Up arrow | W |
| Turn the nose against your motion | Down arrow | S |
| Fire the cannon | full stop | left Shift |
| Afterburner | comma | Q |
| Drop a bomb | `-` (if not, see W5's protocol, part 1) | R |
| Zoom all the way out while held | M | E |
| Pause | Esc | Esc |

## 2. The core: the easy bot and the hard bot (25 min)

**This part decides** the plan's check: questions 1, 2 and 3.

**Setting up.**
1. In the main menu, `Spela` is the top row: press Enter.
   - The setup's title says `Duell`, and the cursor is on `Läge`.
   - `Bana` says `Tvillingarna`, `Regler` says `Modern`, and `Serie` says `en match`. Leave them so.
2. Go Down to `Spelare 2`. At `fa526c3` that is eight presses: `Bana`, `Regler`, `Serie`, `Spelare 1`, its three rows, then `Spelare 2`.
3. Press Left four times. The row goes `ingen`, `bot, svår`, `bot, medel`, `bot, lätt`. Stop at `bot, lätt`.
   - Left gets there whatever profiles you have. Right goes through your profiles first.
4. Leave the rest. Both ships are `jagare, efterbrännare` with 4 bombs and 3 lives.
5. Go Down to `Starta`, the last row, and press Enter.

**Six matches, in turns:** easy, hard, easy, hard, easy, hard. Play each one to win.
- A match ends when one ship has no lives left. Neither rule set has a time limit.
- **Between matches.** The results screen ignores keys for its first second and a half. Then:
  1. Enter (`Till menyn`), then Enter (`Spela`).
  2. Go Down to `Spelare 2`.
  3. Press Right twice for `bot, svår`, or Left twice for `bot, lätt`.
  4. Go Down to `Starta` and press Enter.
- **A match that drags on.** After five minutes you may stop it: Esc, Down, Enter (`Avbryt matchen`). Note that you did; it answers T3.
- **A warm-up, if you have not flown for a while.** Play one match against `bot, medel` first (Left three times from `människa`). It does not count. Note its result for T1.

**What you should see.** I read this in the code and the data; I have not seen it.
- The three levels differ in how quickly the bot reacts, how well it aims, how eagerly it attacks, and whether its aim allows for gravity (FX_R12.04).
- After you lose a life, your ship blinks and your display says `Skyddad … s` for two seconds. The bot should not fire at you then (FX_R12.10).
- The results table has a column `krascher`: deaths by flying into a planet or a wall.

**Answer questions 1–3 now, before you read on.**

---

*Parts 3–6 can be done in any order.*

## 3. Waves on Vågbrytaren (12 min)

**This part decides nothing.** It informs questions 4 and 5, T5–T8, and decisions A, B, G and L.

**Setting up.**
1. Choose `Spela`. At `Läge`, press Left once for `Vågor` (or Right three times).
   - The title says `Vågor`, and `Bana` says `Vågbrytaren`.
   - The fourth row is now `Fiender`, at `medel`.
   - The level's description is under the menu.
2. Set `Spelare 2` to `ingen`: press Left or Right until it says so. Do the same for `Spelare 3` and `Spelare 4` if part 4 changed them. One player is enough.
   - **With a second person:** leave `Spelare 2` at `människa`. They fly with W, A, D and left Shift.
   - A bot in a seat flies on your side, at its level.
3. Go Down to `Starta` and press Enter.

**What you should see.** I read this in the code and the level file; I have not seen it.
- You start on the planet's surface, beside the pad on its top, and come to rest landed and whole: `Skrov 100   Sköld 50`.
- Your display says `Liv 3   Överlev vågorna` and `Våg 1 av 6 om 5 s`.
- When a wave comes in:
  - the line becomes `Våg 1 av 6   Fiender kvar 3`;
  - for three seconds a line more says `Våg 1 av 6 är här!   Fiender 3`;
  - a rising tone sounds.
- The enemies are red, as player 4 is. Each has the outline of its class. They blink for two seconds as they come in, and cannot be hurt then.
- The six waves:

| Wave | Comes | Pause before it |
|---|---|---|
| 1 | three drones, from the left edge | 5 s from the start |
| 2 | two fighters, from the right edge | 10 s after wave 1 is beaten |
| 3 | the drones and the fighters | 10 s |
| 4 | the bomber from the top, two drones escorting it, and the three drones | 12 s |
| 5 | the minelayer and a fighter flying a ring round the planet, the fighters and the drones | 12 s |
| 6 | the bomber and its escort, the fighters, the minelayer and its ring fighter | 15 s |

- The pad on the planet's top refuels and repairs you. The enemies cannot use it. Alone, it is drawn in your colour; with two players or more, in white.
- The minelayer's mines lie still where it lays them. They arm after a second, go off when a ship comes within 40 e, and are gone after 45 s.
- The bomber comes at you from above and drops bombs.
- The results say `Alla vågor slagna (6)` or `Föll efter … av 6 vågor`, and `Vågor slagna: … av 6   Fiender nedskjutna: …`.

**Steps.**
1. Play once at `medel`, to the results.
2. If there is time, play once more at `lätta` or `svåra`: at `Fiender`, press Left or Right.

## 4. Three bots and you (5 min, optional)

**This part decides nothing.** It informs T4: in the builder's long runs, bots died by planets and walls more often in crowded matches than in duels (`docs/adr/0063`).

1. In the setup, at `Läge`, choose `Duell`. At `Bana`, press Right once for `Grottan`, a cave where everything falls.
2. Set `Spelare 2`, `Spelare 3` and `Spelare 4` to `bot, medel`. From `ingen`, that is Left twice. Every ship fights for itself.
3. Play one match. If you are out and the bots fight on, you may stop it.
4. Note any bot that flew into the floor or a wall on its own, and the `krascher` column in the results.
5. Set `Spelare 3` and `Spelare 4` back to `ingen`.

## 5. W6's objects in a test play (8 min, optional)

**This part decides nothing.** It informs T9 and decisions I, J, L and M.

No shipped level has a star, a cannon turret, a pickup, an explosive container or a mine (F1). To meet them, you place them in the editor.

1. In the main menu, choose `Editor` (Down twice, Enter). Its title says `Editor: ny bana`. The help line at the bottom lists the keys.
2. Near one of the start points, place one of each:
   - K, then a click: a cannon turret;
   - L: a pickup;
   - C: an explosive container;
   - I: a mine;
   - B: a planet. Then press V, click the planet, and set `Stjärna` to `ja` in its properties.
3. Press T and click beside them. A test play starts there. (F5 starts one from the first start point.)
4. Fly past each. Take the pickup, shoot the container, set off the mine, and come near the turret and the star. Esc goes back to the editor.
5. If there is time:
   - set the mine's `Förankrad` to `nej`: it should fall;
   - set the pickup's `Massa` to 4, put it next to the planet, take it there, and try to lift off (flight-lab N3).

**What each is by default** (`assets/data/editor/defaults.json`):
- **The turret** aims at every ship and fires the cannon. It sees 120° round its direction, turns 90° a second, and is destroyed by 40 damage.
- **The pickup** gives 30 fuel and 2 bombs.
- **The container** is destroyed by 20 damage, and its blast has a strength of 1,500.
- **The mine** stays where it lies. It goes off within 40 e, with a strength of 800.
- **The star** burns 20 a second at its surface, less further out, and nothing from 400 e from its centre. Touching it destroys a ship.

**How they are drawn** (`docs/adr/0062`):
- the container is a yellow crate with a cross;
- the mine is a red ring with six spikes, and a faint ring shows where it goes off. A mine that stays put stands on a foot;
- the turret is a ring with a barrel. It is red when it aims at every ship, and faint lines mark the edges of its view;
- the pickup is a white diamond with a mark for each thing it gives: a yellow dot for fuel, a white ring for energy, a red tick for rounds, an arrow for a change of mass, a square for a change of size;
- the star is filled bright, with twelve rays, and a faint red ring where its heat ends.

## 6. A small Waves level in the editor (10 min, optional)

**This part decides nothing.** It informs T10 and decisions D, E, F and H.

1. In the editor, press Ctrl+N for a new level. With changes not saved, the first press only warns; press again.
2. With nothing chosen, the panel shows the level's properties. At `Lägen`, turn `vågor` on and `duell` off.
3. **A path.** Press Y and click four or five points in a ring. Click the first point again to close it as a loop; Enter would end it open.
4. **Two ships.** Press H and click twice, away from walls and from each other. Each is an enemy fighter that hunts.
   - Press V and click one of them.
   - In its properties, set `Beteende` to `följ väg`. A row `Väg` appears; choose your path there.
5. **A group.** Press U and click both ships. They are ringed, and the line under the canvas should say `… är med i gruppen grupp-1.`
6. **A wave.** Press V and click an empty spot, so that nothing is chosen.
   - In the level's properties, set `Vågor` to 1.
   - Under `Våg 1:` your group is on. Set `Paus` to 3.
7. Press F5. After three seconds both ships should come in. One flies your loop, and the other hunts you.
   - The test play ends by itself when the wave is beaten or your lives are gone. Esc ends it sooner.
   - If it does not start, the line under the canvas says why (`Provspelet kan inte börja: …`), and `Fel och varningar` lists the problems.
   - If a ship ends up inside a wall, note it (flight-lab H1) and leave with Esc.

## 7. Questions

1. **The easy bot.** Of your three counted matches against `bot, lätt`, how many did you win? (… of 3) And winning was: (too easy / about right / hard work / luck)
2. **The hard bot.** Of your three counted matches against `bot, svår`, how many did it win? (… of 3) Could you learn to beat it? (yes / maybe / no)
3. **Fair.** Did the bots feel fair? (fair / mostly: what was not / no: what). If the easy and the hard bot differ, answer for each.
4. **The Waves.** How far did you come at `medel`? (all six / fell after … of 6) Did each wave feel harder than the one before? (yes / uneven: which / no)
5. Would you play the Waves again? (alone / with someone / no: why)
6. What did you miss most, or what bothered you most? (one sentence is enough)

**The checks.** Answer these after questions 1–3.

- **T1 The middle level.** If you played `bot, medel`: did it sit between the easy and the hard bot? (between / like the easy / like the hard)
- **T2 What the bot did.** Did you see it:
  - dodge your fire?
  - keep clear of the planets?
  - fire at you while you blinked after coming back? It should not.
  - die by its own crash (`krascher`)?
  - do anything no person could? What?
- **T3 How long.** Roughly how long were the matches? Did you stop any? Did the easy bot hang back?
- **T4 Three bots (part 4).** Did a bot fly into the floor or a wall on its own? How many `krascher` did the results show?
- **T5 The start and the pad on Vågbrytaren.** Did you start landed and whole? Did you use the pad? Did it look like yours? With two players or more it is white, which is also player 3's colour and the colour of a pad open to all (F7).
- **T6 A wave coming in.** Did you notice it: the line, the tone? Were three seconds enough to read the line?
- **T7 The enemies.** Could you tell the drone, the fighter, the bomber and the minelayer apart, and from your own ship? Did their blinking as they came in seem fair? With a player 4, could you tell player 4 from the enemies? They share red, and differ in outline.
- **T8 Mines and bombs.** Did you see the minelayer's mines before they went off? Did an enemy blow itself up on its own side's mine (flight-lab B1)? Could you dodge the bomber's bombs? Did a mine you set off feel like a mine (flight-lab N6)?
- **T9 The objects (part 5).** At play zoom, could you tell what each object is, and what the pickup gives? Did the turret aim as you expected? Could you see where the star's heat begins? With a mass of 4, could you lift off?
- **T10 The editor (part 6).** Did the path, the behaviour, the group and the wave work as you expected? Where did you get stuck? The tool bar has `Väg` (path) two buttons from `Vägg` (wall): did you mix them up?

## 8. Decisions you can give at any time

These are questions the ADRs and the reviews leave to you. Until you answer, what is built stands.

**Needed at the gate** (section 9):

- **D. A wave as an event (FX_R11.22; `0066`, question 1).** The requirement asks for groups "som en händelse kan skicka in". In W6 the waves send groups; the events that can send them come in W7. (a wave counts, and the requirement is judged now / it waits for W7's events)
- **I. What a pickup's "vapen" means (FX_R07.03.11; `0062`).** As built, a pickup gives rounds of a weapon the ship already carries. (as built / it may give a weapon the ship does not carry)
- **J. How hard turrets aim (FX_R06.10; `0062`).** The requirement lets a turret leave gravity out at the lowest difficulty. `0062` said higher difficulties would come with W6's bots. None was built: every turret leaves gravity out. Turrets on mother ships wait for W8. (lowest only is enough / higher difficulties later: in which wave / other)

**Best answered before the gate freezes level format 6:**

- **A. Endless Waves (`0065`, question 1).** As built, the match is won when the level's last wave is beaten. (as built / go on without end, each round harder)
- **F. A group of a class and a count (`0066`, question 3).** As built, a group is the ships the builder placed and named. (as built / a class and a count, placed by the game; this changes the level format)

**Any time:**

- **B. Enemies protected as they come in (`0065`, question 3).** As built, each ship of a wave is protected for two seconds, as a ship that comes back is. (as built / unprotected / other)
- **C. Enemy classes and W8's player classes (`0065`, question 2).** As built, the enemy fighter and bomber are classes of their own (`enemy-…`). (separate, as built / the same classes as W8's player Fighter and Bomber)
- **E. A count per group in a wave (`0066`, question 2).** As built, the panel turns a group on or off in a wave. (enough / a count per group)
- **G. The wave's line (`0066`, question 4).** As built, it shows for three seconds in each player's display. (as built / longer: … s / one line across the middle of the screen)
- **H. A new group's name (`0066`, question 5).** As built, it follows the interface's language: `grupp-1` or `group-1`. (as built / from the editor's defaults file, like other names)
- **K. How bot crashes are counted in the Waves (`0065`, addendum).** The plan bounds deaths by planets and walls as a share of matches. In the Waves the builder bounds them per ship: at most 2.5 % of the enemy ships. Counted by matches, the builder's run had 4 of 8 at easy, 1 of 8 at medium and 2 of 8 at hard. (per ship, as built / per match / other)
- **L. What a mine does to the ship that sets it off (flight-lab N6).** A ship that sets off a laid mine at the edge of its 40 e takes 9–18 damage and is pushed about 90 e/s. (as built / more harm / other)
- **M. The mass pickup's bounds (flight-lab N3).** A pickup may multiply a ship's mass by 0.25 to 4. At 4, a ship cannot lift off from a planet that pulls 80 e/s². At 0.25, a nearby bomb throws it at a wall. (as built / narrower: … to …)

Questions that play does not touch are left out here; the gate reports list them.

---

*If you are playing, you need read no further, except the form in section 12 and the signature in section 13. No answer is written in below. The answers are yours, and are written in word for word only once you have given them.*

## 9. Traceability: what each part can decide

The status is as in `docs/krav/krav.yaml` at `fa526c3`.
- No W6 requirement has a `manuell:` line, so no answer here closes a requirement by itself.
- The plan's gate criterion 4 asks for the human check, signed, "med en rad per krav som vilar på den". The ADRs name two requirements that rest in part on a person's judgement: FX_R12.04 (the levels as felt) and FX_R09.01.04 ("allt hårdare"). See F5.

| Part or question | Requirement | Status | What your answer can do |
|---|---|---|---|
| Part 2, Q1–Q3 | The plan's W6 check; FX_R12.04 | klar (on tests) | **Decides the check.** A "no" gives values to try for a level in `bots.json`. |
| Q3, T2, T3 | FX_R12.01, FX_R12.10 (W3); FX_R12.02, FX_R12.03 | klar | Impression. A "no" names a fix. |
| T1 | FX_R12.04 | klar | Impression of the middle level. |
| Part 4, T4 | `0063`, open point "Crowded matches" | — | Says whether crowded crashes matter. |
| Part 3, Q4, Q5 | FX_R09.01.04 | klar | Impression. "Not harder" proposes a change to Vågbrytaren's waves. "Harder" is measured as the hull and shield each wave sends, without weapons (`krav-fiender.md`, note 4). |
| T5–T8 | FX_R12.06; FX_R14.19 (W1, pågår) | klar; pågår | Impression; fixes to how enemies, the pad and mines are drawn. |
| T6, G | FX_R15.02 (W3, pågår) | pågår | Impression of the wave's sound; G may change `waves.bannerSeconds`. |
| T7, B, C | FX_R12.06 | klar | Decisions B and C. |
| Part 5, T9, I, J, L, M | FX_R07.03.11, FX_R06.10 (Ska, pågår); FX_R07.03.02, .07, .14, FX_R05.10, FX_R03.10, FX_R03.15 | pågår; klar | **I and J** are what lets the gate move the two requirements in progress (plan's gate criterion 2). The rest is impression. |
| Part 6, T10, D, E, F, H | FX_R11.22 (Ska, pågår); FX_R11.23, FX_R12.07 | pågår; klar | **D** decides whether FX_R11.22 can be judged at this gate. |
| A, F | Level format 6 | not frozen | An answer that changes the format is best given before the gate freezes it. |
| K | The plan's automatic proof for W6 | — | A decision on how it is counted. |

**How the answers are read.**
- Questions 1 and 2 need the counts. A general "yes" or "fine" does not answer them.
- A "yes" to a decision you did not try yourself is written as given "without your own check" (`docs/adr/0009`).
- **Where the answers go:** W6's gate report (`docs/waves/W6/grindrapport.md`), under "Beställarens svar", as `docs/adr/0009` says:
  - the question and the answer, word for word;
  - the date, and where the answer was given;
  - nothing beyond what the answer covers.

  You are told that your answer is written in, and where.
- **After the playtest,** the playtest leader reads your answers, the log and the saved matches, and writes `docs/waves/W6/spelprov-resultat.md`.

## 10. What only play can tell

The protocol cannot know these until a person plays:

- **The core:**
  - whether you can beat the easy bot, and whether the hard bot can beat you;
  - whether either of them feels fair.
- **Each level:**
  - whether the easy bot is beatable but still a fight, or so cautious that matches drag on. It fires from at most 500 e and closes in at half speed, against the hard bot's 1,000 e and full speed (`bots.json`).
  - whether the hard bot feels skilled or superhuman. It thinks again every 0.05 s, has no aim error, and aims along the predicted paths.
  - whether the middle level sits between them.
- **Match length.** There is no time limit, and two bots of one level often reached the builder's 180 s cap in the ladder. How long a match against a person runs is not measured.
- **The bots' manners.** Whether a person sees the bot dodge, repair, avoid planets and spare a protected ship, and whether that reads as clever or as cheating.
- **The Waves:**
  - whether one person alone gets through them at medium;
  - whether each wave feels harder;
  - whether a wave's coming in is noticed;
  - whether the four enemy classes can be told apart at play zoom;
  - whether the blinking on arrival seems fair;
  - whether the minelayer is a threat or mostly destroys itself (flight-lab B1).
- **The objects and the editor:**
  - whether the objects and a pickup's marks can be read at play zoom;
  - whether a mine feels like a mine;
  - whether a person can use the path, behaviour, group and wave tools without help.
- **The sounds,** above all the wave's rising tone.
- **The build that is played.** You play after W9. W8 plans to change the bots: the hardest level is to use slings and curved shots (FX_R12.05), and bots in multiplayer modes get names and personalities (FX_R12.09). W8 also adds ship classes to the setup. This protocol was written for the bots of `fa526c3`, and it cannot know which bots you will meet (F8).

The author of this protocol has read the code, the data and the documents. They have not started the program, seen the screen or heard anything.

## 11. For the builder: what was checked, and findings

**Scope.** Checked 2026-12-02 against commit `fa526c3` on branch `w6`. I read every file from a clone of `fa526c3` in my scratch folder, so changes to any working tree do not affect what I read.
- **Run:** only `git`, and short Python scripts that read the twelve level files, the editor's defaults and the ship files.
- **Not run:** no Gradle task, no game window. Nothing heard.
- **Changed:** nothing in the repository except this file. Nothing was committed.

**Read.**
- **Plan and requirements:** the plan's W6 section and gate criteria; the W6 requirements in `krav.yaml`; FX_R12.01–.13.
- **ADRs:** `0062`–`0066` in full.
- **Reports at `fa526c3`:** all seven in `docs/waves/W6/`. Also W5's protocol.
- **Reports not committed:** in the main working tree, the gate reviews `krav.md`, `arkitektur.md` and `flyglabb.md` (all of `9a6a186`). In the builder's `w6` worktree, the draft `omfang.md`, and the build outputs `ai/build/bots/stege.md` and `fiender.md` (22:36–22:37), `build/soak/rapport.md` (22:46) and `build/smoke/rapport.md` (22:47).
- **Data:** `vagbrytaren.json` and the five duel levels; `bots.json`; `tuning.json`; `rules/modern.json` and `klassisk.json`; the five ship files; `weapons/mine.json`; `editor/defaults.json`; `assets/text/sv.json`.
- **Code:** as in the table below.

| Claim in the protocol | Where (read, not run) |
|---|---|
| The main menu's rows | `GameFlow.java` 776–783 |
| The setup's rows, `Fiender` in place of `Serie` in the Waves, and the mode cycle | `DuelSetup.java` 367–438, 454–498 |
| A seat cycles guest, free profiles, `bot, lätt`, `bot, medel`, `bot, svår`, `ingen`; new seats start as `människa`, `människa`, `ingen`, `ingen` | `DuelSetup.java` 164–198, 208 |
| The setup is kept between matches; the cursor starts at the top; the results ignore keys for 1.5 s; `Avbryt matchen` leads to the main menu | `GameFlow.java` 246–255, 97, 468–483; `MenuList.java` |
| The menu path to `bot, lätt`, seen in the builder's smoke run | `build/smoke/rapport.md` (the `w6` worktree) |
| A bot flies at its seat's level; the saved match names it; the Waves put every seat on team 0; the enemies fly at the `Fiender` level | `GameMatch.java` 78–121 |
| The displays' lines, `Spelare 2 (bot)`, `Skyddad … s`, the wave lines | `GameView.java` 684–757; `sv.json` 140–159 |
| The results' titles and lines | `GameFlow.java` 1027–1054, 1091–1120; `sv.json` 79–92 |
| A protected ship blinks; enemies are red (`EMBER`, player 4's colour), with their class's outline | `GameScene.java` 86–112, 156–166; `PlayerLook.java` 14–15 |
| A shared team's pad is drawn `LIGHT` | `LevelMarks.java` (`teamColour`, from `bc7bcb3`) |
| Vågbrytaren's starts, pad, enemies, path and waves; the starts landed and whole | `vagbrytaren.json`; `WavesGameTest`, the test added in `bc7bcb3` |
| No time limit; protection 2 s; the wave's line 3 s; the mine's values | `rules/*.json` (`timeLimit` 0); `tuning.json` 28, 98; `weapons/mine.json` |
| The test play: player 1 alone, the Waves when the level is for the Waves and not for the duel, enemies at medium | `GameMatch.java` 223–249 |
| The editor's keys, help line, tools and words | `EditorModel.java` 90; `sv.json` 236–298 and the `tool.`, `field.` and `choice.` keys |
| A click on an empty spot with V lets go of the choice | `EditorPointer.java` 91–101 |

**Assumed.**
- That `tee` passes the game's log through, as W4 and W5 assumed.
- That libGDX names keys by their place on an American keyboard (W4's F4).

**Not checked.**
- How long anything takes in the real window, apart from the smoke run's figures. It drew the main menu 3.30 s after start, and the duel 0.05 s after the key.
- Whether the slow ladders still pass at `fa526c3` (F2).

No obstacles (*Hinder*) and no defects (*Brister*). Severity: **Notering** (note).

| No. | Severity | What | Where | Why it matters, and proposal |
|---|---|---|---|---|
| F1 | Notering | No shipped level holds a star, a turret, a pickup, a container or a mine. So a player meets W6's objects only by building them, and the cannon turret, one of FX_R12.06's five enemy types, appears in no shipped play | A read-only summary of `assets/levels/*.json` at `fa526c3`: those lists are empty in all twelve, and no body has `star`. Vågbrytaren has 10 enemies, 1 path, 6 waves and no turret | FX_R07.03.02, .07, .14, FX_R05.10 and FX_R12.06 are `klar` on tests, but a player of the shipped game never sees them. Part 5 has the customer build them. Proposal: give Vågbrytaren a turret, and one level some of the objects |
| F2 | Notering | The Waves' balance figures predate the fix to Vågbrytaren's starts. The figures are `0065`'s table and the flight-lab judge's 48 matches. In the only ladder outputs I found, the ladder ran at 22:37; `bc7bcb3` moved the starts onto the planet at 23:08 | `ai/build/bots/fiender.md` in the `w6` worktree; `git log` of `bc7bcb3`; `docs/waves/W6/flyglabb.md` (of `9a6a186`) | Before the fix, players lost their shield and 18 of hull before the first wave (`bilder-grind.md`, B2). The figures may now be easier. The gate also needs `check`, which runs the slow ladders. Proposal: run `:ai:slowTest` at the gate's commit and quote it in the gate report |
| F3 | Notering | The bot's level is not on screen. The bot's display says `Spelare 2 (bot)`, and its row in the results says `bot` | `sv.json` 140 and 89; `GameView.java` 689–692; `GameFlow.java` 1094 | Part 2 has the customer switch levels between matches and keep count. A slip would not show; the saved matches carry the level (`0063`), so the leader can check afterwards. Proposal: `Spelare 2 (bot, svår)` on the display and in the results |
| F4 | Notering | No telemetry analyst's report for W6 existed when I wrote this. The flight-lab judge's gate report did, uncommitted, and its playtest questions are here: B1 and N6 in T8, N3 and N6 as decisions M and L, H1 in part 6 | `docs/waves/W6/` in the main working tree at 23:20 | Questions from a later telemetry report are missing. Add them when it comes |
| F5 | Notering | No W6 requirement has a `manuell:` line. The plan's gate criterion 4 asks for "en rad per krav som vilar på den" | `krav.yaml` at `fa526c3`; `genomforandeplan.md`, "Våggrinden" 4 | The gate report has to say which requirements rest on this check. By the ADRs: FX_R12.04, as felt (`0063`), and FX_R09.01.04's "allt hårdare" (`0065`). Or it has to say that none does. Section 9 proposes the first |
| F6 | Notering | A test play from the editor is still player 1 alone. W5's F10 proposed a bot once W6 brought bots that can be chosen | `GameMatch.java` 240 (`players = List.of(0)`) and 249 (the level's enemies at medium) | A builder can try enemies in a test play, but cannot test a duel against a bot. Proposal as in W5: let a test play seat a bot |
| F7 | Notering | A pad that several players share is drawn white (`Palette.LIGHT`). White is also player 3's colour and the colour of a pad open to all | `LevelMarks.java` (`teamColour`, `bc7bcb3`); `PlayerLook.java` 14–15 | With three players in the Waves, player 3 may take the pad as theirs. No player can tell that the enemies cannot use it. T5 asks |
| F8 | Notering | The customer plays after W9. W8 plans changes to the bots: FX_R12.05 (slings and curved shots at the hardest level) and FX_R12.09 (names and personality). It also adds ship classes to the setup | `krav.yaml`; the plan, W8 | The plan's W6 question is then answered about a later bot, and part 2's row counts may not hold. Proposal: before the customer plays, re-check the key presses and words, and say in the gate report which build was played and what it changed in the bots |

## 12. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W6/spelprov-anteckningar.md`.

```
Date:              Played by: (alone / with …)       Build (commit):
Computer, screen:
Part 2, in order (E = easy, H = hard; W = you won, L = the bot won, D = draw, S = stopped):
  warm-up (medium): …   1 E: …   2 H: …   3 E: …   4 H: …   5 E: …   6 H: …   (more tries: …)
1:
2:
3:
4:
5:
6:
T1:      T2:      T3:      T4:
T5:      T6:      T7:      T8:
T9:      T10:
D:  I:  J:  A:  F:  B:  C:  E:  G:  H:  K:  L:  M:
Anything else:
```

## 13. Signature

This is the human check for W6 in `docs/genomforandeplan.md`: *Känns botarna rättvisa? Går det att vinna mot den lätta och förlora mot den svåra?*

**Not signed.** Nothing in this protocol is approved.

```
Answered and signed by the customer: ______________________________

Date: ______________     Answers given in: (the chat / spelprov-anteckningar.md)
```

Only you sign. The gate report (`/vaggrind W6`) has the same line. If you answer in the chat, the builder copies your words into both places, as `docs/adr/0009` says, and tells you where.
