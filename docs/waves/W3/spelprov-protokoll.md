# Playtest W3: duel and first bot

Two people at one computer, or you alone against the bot. About 35 minutes, a little under 40 with a gamepad. **All of it is optional.** The build goes on either way, and what you do not answer stays unconfirmed until you say something. Answer in the chat whenever you like, for example "1 yes both, 2 okay, T1 all shown", or write in `docs/waves/W3/spelprov-anteckningar.md`. A form to copy is in section 12.

| Part | Time |
|---|---|
| 1 Start and controls | 2 min |
| 2 Keyboard and text size | 3 min |
| 3 Ten matches | about 16 min |
| 4 Pushing and piles | 5 min |
| 5 Close to the bot | 3 min |
| 6 Gamepad, if you have one | 3 min |
| 7 Questions | 5 min |

**W2 in the same session?** W2's flight check (`docs/waves/W2/spelprov-protokoll.md`, five minutes, written in Swedish) is still unanswered and can be done first. It holds as written, with one difference: the game now opens on a main menu. Choose `Flyglabb` (Down, Enter). Esc in the flight lab saves the flight and goes back to the menu instead of quitting.

**Decided in advance.**

- If two people play and both answer "yes" to question 1, the plan's question for W3 is answered yes. If you play alone, your answer is input, and the plan's question about two people stays unconfirmed.
- "Good" or "okay" on question 2 accepts the sounds as they are. "Disturbing" becomes proposals for changed sounds.
- "Yes" on T1, T2 and T3 closes the wave's technical checks. Other answers become fixes.
- "Yes" on T4a and T4b accepts the collision fixes as seen in play. Anything but "fine" on T4c becomes a fix in this wave.
- "Yes, it fought" on T5b confirms the bot's change after the gate review (`docs/adr/0036`): it backs away only from a landed ship. The other answers to T5 become changes to the bot.
- No answer stops the build. The W3 gate is passed only when you have answered.

**The screen text is in Swedish.** The game has only Swedish so far; the choice of language comes in a later wave. Below, what you see on screen is written `like this`. Distances are in the game's unit e, speeds in e/s. A fighter is 12 e long.

| On screen | Means |
|---|---|
| `Spela`, `Flyglabb`, `Editor` (`kommer senare`), `Inställningar`, `Avsluta` | Play, Flight lab, Editor (coming later), Settings, Quit |
| `Duell`: `Bana`, `Regler`, `Serie` (`en match`), `Spelare 1`–`4`, `liv`, `skepp och utrustning`, `Starta` | Duel setup: level, rules, series (one match), player 1–4, lives, ship and equipment, start |
| `människa`, `bot`, `ingen` | a person, the bot, nobody |
| `Tvillingarna`, `Grottan`, `Månringen` | the Twins, the Cave, the Moon Ring (levels) |
| `Modern`, `Klassisk` | Modern, Classic (rule sets) |
| `Paus`: `Fortsätt`, `Avbryt matchen` | Pause: continue, abort the match |
| `Spelare 2 vann`, `Oavgjort`; `Nästa match`, `Till menyn` | Player 2 won, draw; next match, to the menu |
| `Skrov`, `Sköld`, `Energi`, `Bränsle`, `Fart`, `Kanon`, `Liv`, `Skyddad`, `Tillbaka om`, `Ute` | hull, shield, energy, fuel, speed, cannon, lives, protected, back in, out |
| `Textstorlek`, `Tangenttestare`, `Nere just nu` | text size, key tester, held now |
| `Styrning, spelare 3`, `Styrsätt med handkontroll`: `peka dit`, `sväng` | controls for player 3, gamepad steering: point there, turn |

## 1. Start and controls (2 min)

In the folder `fysix2`, with the screen awake and the sound on, run `./gradlew run`. Connect the gamepad first, if you have one.

The game opens on the main menu: `Spela`, `Flyglabb`, `Editor` (cannot be chosen yet), `Inställningar`, `Avsluta`. The arrow keys, Enter and Esc work the menus. Quit with `Avsluta` (Up from `Spela`, Enter); Esc does nothing on the main menu.

| | Player 1 | Player 2 |
|---|---|---|
| Turn | left and right arrow | A and D |
| Thrust | Up arrow | W |
| Turn the nose against your motion, so that thrust brakes | Down arrow | S |
| Fire | full stop (.) | left Shift |
| Afterburner, a short burst | comma (,) | Q |
| Zoom all the way out while held; zoom in and out | M; L and K | E; 2 and 1 |
| Pause | Esc | Esc |

Player 1 is green, player 2 yellow with a dot in the middle. Each has their text in a corner: hull, shield, energy, fuel, speed and lives. The picture splits in two when you are far apart and joins when you come close. A destroyed ship comes back after 2 s and blinks while it is protected. Only the afterburner uses fuel in this wave.

The results ignore keys for their first 1.5 s, so a shot fired as the match ends does not skip them. After that, the fire key also chooses in the menus.

## 2. Keyboard and text size (3 min)

1. **T1 Key tester.** `Inställningar` (Down twice, Enter), then `Tangenttestare` (Up three times, Enter). Player 1 holds Up, Left and full stop; player 2 at the same time W, A and left Shift. Are all six on the line `Nere just nu`? Let go, and try Up, Right and full stop with W, D and left Shift. Last, add comma and Q. Alone: use both hands. Esc goes back.
2. **T3 Text size.** Go down to `Textstorlek` (eleven rows) and press Right twice, to 150 %. Does the text grow? Set it back to 100 % with Left. Esc to the main menu; the settings are saved then.

## 3. Ten matches (about 16 min)

**Two people:** Enter on `Spela`, Up once (to `Starta`), Enter. That gives the Twins, Modern rules, one match at a time, and both of you as people with three lives.

**Alone:** Enter on `Spela`, Down seven times to `Spelare 2`, Right so that it says `bot`, Down five times to `Starta`, Enter. You are player 1.

- **After each match:** wait 1.5 s. After a win, Enter takes you to the main menu, where Enter, Up, Enter starts the next match with the same choices. After a draw, Enter starts the next match at once; to change level after a draw, choose `Till menyn` instead (Down, Enter).
- **Levels and rules:** matches 1–3 the Twins, 4–6 the Cave, 7–8 the Moon Ring, all Modern; 9–10 the Twins under Classic.
  - To change level, in `Duell`: Down once to `Bana`, Right once, Up twice to `Starta`, Enter.
  - For match 9, in `Duell`: Down once, Right once (back to `Tvillingarna`), Down once to `Regler`, Right once to `Klassisk`, Up three times to `Starta`, Enter.
  - In the Cave, gravity pulls straight down, and the forecast line ignores walls, so it runs through the floor; that is known. Under Classic, any wall kills at a touch, there is no forecast line, the view's scale is fixed, and speed is held back only at 1,500 e/s.
- **Listen** for the engine, the shots, hits on shield and on hull, walls, crashes between ships, the explosion, landing (the Cave's floor), coming back, and two warnings: hull under 30, and fuel under 20 (the ninth afterburner burst in one life). The volume is under `Inställningar`. There is no music yet.
- **Notice** draws (the last ships destroyed at the same moment), head-on crashes that destroy both ships, and how easily walls kill. Alone against the bot: whether it stands still, dodges, or hangs on the far side of the Moon Ring's planet, and how long a duel there takes.
- If a match drags on until it is boring: Esc, Down, Enter (`Avbryt matchen`), and say so in your answer. Against the bot on the Moon Ring this was common before the gate fixes and should now be rare (`docs/adr/0036`).
- **After the tenth:** answer question 1 before you decide on an eleventh.

## 4. Pushing and piles (5 min)

New since the last version of the game: a ship pushing another now moves both, and three or four ships piled against a wall no longer sink into each other. Only you can say how that looks and sounds.

**Set up.** Enter on `Spela`. Set `Bana` to `Grottan`, `Regler` to `Modern` and `Spelare 3` to `människa` (Right on each row until it says so), then go down to `Starta`, Enter. Nobody flies player 3 (white, with a crossbar). It falls onto the ledge above player 1's start and lands there. If a gamepad is connected, leave it alone: it is player 3's. The picture may split in three.

1. **Push.** Player 1 flies out from under the ledge (turn right first; the ledge is above you), climbs, and lands on the ledge to the right of player 3. Push player 3 slowly to the left until it lies against the cave wall. Do both ships move as you push? Bump it lightly a couple of times and pull away: do the ships ever seem stuck to each other?
2. **Pile of two.** Player 1 lands on top of player 3, against the wall. If it slides off, try again; a minute is enough. Listen for ten seconds.
3. **Pile of three.** Player 2 flies over the pillar (about 20 s) and lands on top of player 1, against the wall. Do the three stay piled, or do they sink into each other, shake or jump? Listen for ten seconds.
4. **Other sounds during a pile.** The ship on top points its nose straight up and fires for three seconds. Do you hear the shots? Do you hear the engines' hum? Do not fire from lower in the pile: the shots hit the ship above.
5. Esc, `Avbryt matchen`.

**Alone:** set `Spelare 2` back to `människa`; nobody flies it. Do steps 1, 2 and 4 with yourself on top.

**Four people** (two with gamepads): set `Spelare 4` to `människa` too, and land all four in the pile.

While you play, here or in section 3: if you ever see a ship fly hard into another that lies against a wall, bounce off the wall, and the one at the wall take no damage and make no crash sound, note it (T4d). At the speeds of Modern this is rare.

## 5. Close to the bot (3 min)

Since the last version, the bot raises its aim at a ship that has landed, and backs away from a landed ship nearer than 300 e (25 ship lengths) to get room to aim down at it. A ship in flight it fights at any distance (`docs/adr/0036`). If you played alone in section 3, you have met it: do these two steps in one of your Cave matches instead.

**Set up.** Enter on `Spela`. Set `Bana` to `Grottan`, `Regler` to `Modern`, `Spelare 2` to `bot` and `Spelare 3` to `ingen`, then `Starta`, Enter. Player 1 flies; the other person watches.

1. **Land and sit still** on the Cave floor; you start just above it. Does the bot finish you, and in about how long? Between bots it takes about a minute.
2. **Up close.** In your next life, fly right up to the bot and stay on its tail, nearer than 300 e. Does it turn and fight? Does it feel fair?
3. Esc, `Avbryt matchen`.

## 6. Gamepad (3 min, if you have one)

**T2.** Enter on `Spela`. Set `Spelare 1` to `ingen`, `Spelare 2` to `bot` and `Spelare 3` to `människa` (Left or Right on each row until it says so). Player 3 is gamepad 1. Go down to `Starta`, Enter.

The left stick points the way: the ship turns its nose there once the stick is at least halfway out. The right trigger is thrust, without steps. A (or R1) fires, B (or L1) is the afterburner, Y zooms all the way out while held, Start or Back pauses. In the menus the stick moves and A chooses.

Try a little and a lot of thrust, point in different directions, fire, the afterburner, and pause. If you have another minute: Esc, `Avbryt matchen`. Under `Inställningar`, Enter on `Styrning, spelare 3`, Down to `Styrsätt med handkontroll`, Right to `sväng`. Esc twice, and start as before; the setup is kept. Now the stick's sideways movement turns the ship. Set it back to `peka dit` afterwards, if you like.

## 7. Questions

1. **The deciding one.** After ten matches, did you want to play an eleventh? (yes, both / one of us / no). Alone: did you?
2. How does it sound? (good / okay / disturbing: say which sound)
3. Did each event have a sound of its own that you could recognise, and did the engine's sound follow the thrust? (yes / no: say which sounded alike, were missing or did not follow)
4. Could you see who was who and what happened: the colours and marks, the shots, the corner text, the picture splitting and joining? (yes / partly: say what / no)
5. Did the matches feel fair: the levels, the start places and, if you met it, the bot? (yes / bot too easy / bot too hard / other: say what)
6. What did you miss most, or what bothered you most? (one sentence is enough)

The technical checks:

- **T1.** Were all the keys you held shown in the key tester? (yes, all / no: say which you held and which were missing)
- **T2.** Which gamepad (make, wired or wireless), and did it work: the menus, thrust without steps, pointing, fire, afterburner, pause? Did you try "turn"? (yes / partly: say what / not seen at all / no gamepad)
- **T3.** Did the text grow at 150 %, and could you read it? (yes / no)
- **T4a.** When you pushed and bumped, did both ships move as you expected, and come apart again? (yes / no: say what)
- **T4b.** Did the pile stay put, without ships sinking into each other, shaking or jumping? (yes / no: say what; say whether two, three or four)
- **T4c.** The sound while ships lay on each other: (fine, quiet until a real bump / a repeating crash or landing sound disturbs / other sounds dropped out: which / both)
- **T4d.** Did you see a ship ram another at a wall with no crash? (no / yes: where)
- **T5a.** When you landed in the Cave, did the bot finish you? (yes, in about … s / no: what it did)
- **T5b.** Up close, did the bot fight? (yes, it fought / no, it ran without firing / other: say what)
- **T5c.** Alone only: on the Moon Ring, how long did a duel against the bot take, and did it end up circling low over the planet with few hits? (about … min / circling: yes or no)

## 8. Decisions you can give at any time

These need no match, though some can be seen in one. Until you answer, what is built stands. W2's decisions A–C and the question about "build it all" are still open in `docs/waves/W2/grindrapport.md`.

- **A. Menu keys.** The arrows, Enter, Space and Esc always work the menus and cannot be changed, so that no setting can lock a player out. Each player's own keys reach the menus too. The requirement says every key can be changed. Is that okay? (yes / no: they must be changeable)
- **B. The menus and the corner text** are drawn as text in the flight lab's font, not with the window and button toolkit (scene2d) the plan named. The toolkit comes with the editor in W5. Is that okay? (yes / no)
- **C. Loose objects** stop shots but are not pushed by them until W4. The duel levels have no loose objects, so it does not show in the game. Is that okay? (yes / no)
- **D. The brake** (choose `broms` under `skepp och utrustning`, instead of the afterburner) uses no fuel. The requirement says nothing about fuel. One result: where the engine is stronger than gravity, the brake holds a ship still above a planet for free. Is that okay? (yes / no: it must use fuel)
- **E. Without the automatic zoom,** under Classic or with the zoom turned off, the scale is fixed: 600 e from the middle to the top edge. You see it in matches 9–10. Is that okay? (yes / no: closer / further out)
- **F. Players' colours and marks.** Player 1 green with no mark, 2 yellow with a dot, 3 white with a crossbar, 4 orange with a tail: four of the game's eight colours. You see player 3 in section 4. Is that okay? (yes / no: say what)
- **G. The font's licence.** The menus and the corner text use the font that comes inside libGDX 1.14.2 (`lsans-15`, named "LSans"). Nobody has checked its licence; `docs/material.md` says so, and neither libGDX's library nor its source package carries a licence for it. How shall it be settled? (I check it / the builder checks libGDX's source repository and writes down what it finds / replace the font)
- **H. The speed cap for shots.** A shot has its own hard cap: the ships' 1,500 e/s plus the cannon's 600, so 2,100 e/s. That way a shot fired forward from a ship at top speed still leaves the ship. The requirement says one hard cap for all objects. The consequence: under Classic, a shot that meets a ship head-on when both ships are near top speed destroys a fresh fighter in one hit. That takes a closing speed of about 3,350 e/s, so it is rare in play. Is that okay? (yes / no: shots get the ships' cap / other)
- **I. Values that differ from the starting values in chapter 21.** You feel them in every match:
  - a wall hurts 0.5 per e/s above 80, not 0.2, so a fighter dies hitting a wall at 380 e/s instead of surviving up to 1,080;
  - the fighter's shield is 50, not 100, and recharges 10 a second after 3 s, not 15 after 2 s;
  - the cannon fires 6 shots a second, not 8, at 600 e/s, not 450; a shot lives 3 s, not 2, weighs 0.05, not 0.5, and does 10 plus a share for its speed, not 8;
  - the fighter weighs 10, plus 1 of fuel, not 100, so against the ship the shot is about as heavy as in chapter 21 (shots push ships only from W4);
  - the Cave's gravity is 40, not 35;
  - the duel levels are 7,000–11,000 e wide, not 3,000–6,000;
  - the camera zooms out in 0.5 s and in over 2.0 s, not 0.4 and 1.5.

  The reasons were not written down. Which shall stand? (as built / chapter 21 / some of each: say which)
- **J. The Cave's start points** are 194 e above the floor or the ledge. A ship nobody touches lands 1.1 s after its protection ends: under Modern it costs shield, under Classic it kills, so a player who does not touch the controls loses all three lives in about 13 s. Is that okay? (yes / no: start lower, or protect longer)
- **K. Ramming while protected.** A ship that has just come back is protected until it fires. If it rams another ship, the other takes damage and the protected one does not. Is that okay? (yes / no: both take damage / a protected ship cannot hurt others)
- **L. The soft speed cap in the Cave** works like air drag under Modern: a falling ship stops gaining speed near 570 e/s. Is that okay? (yes / no)

---

*You who play need read no further than this. There are no answers and no signature below: they are yours, and are written in word for word only once you have given them.*

## 9. Traceability

"Test" means the requirement is done on tests and the answer is an impression on top of that. "In progress" means the requirement is not done. Status as in `docs/krav/matris.md` at commit `974ce11`.

| Item | Requirement | State |
|---|---|---|
| 1 | The plan's question for W3: two people play ten matches; do they want an eleventh? | Waits for a person |
| 1 | FX_R01.04 (several players at one computer), together with T1; alone: FX_R12.13 (a simple bot in Duel) | FX_R01.04 in progress, "W3 (människa)" in `omfang.md`; FX_R12.13 test |
| 2 | The plan's question for W3: how does it sound? | Waits for a person |
| 2 | FX_R15.01 (engine), FX_R15.03 (left, right and distance), FX_R15.08 (32 sounds with priority) | Test |
| 2 | FX_R15.07 (volumes) | In progress; music comes in W9 |
| 3 | FX_R15.02 (a sound per event; pick-up, refuelling, homing and more explosion sizes remain) | In progress |
| 3 | FX_R15.01 (the engine follows the thrust) | Test |
| 4 | FX_R14.19 (colour and shape) | In progress since W1 |
| 4 | FX_R08.12 (shared camera, split screen), FX_R16.01 (display), FX_R08.10 (ring with arrow), FX_R08.11 (zoom all the way out) | Test |
| 5 | FX_R12.01, FX_R12.10, FX_R12.13 (the bot) | Test |
| 5 | FX_R07.14 (start points) | In progress; per team in W8 |
| 6 | Open. Also catches the menus and the results: FX_R16.04, FX_R13.02 (in progress); FX_R16.05, FX_R13.03 (test) | – |
| T1 | The plan's technical check: which keys two players can hold at once. FX_R02.06 (two on one keyboard), FX_R01.04 | In progress; "W3 (människa)" in `omfang.md` |
| T1 | FX_R16.14 (key tester) | Test |
| T2 | The plan's technical check: a gamepad on this computer. FX_R02.04 (thrust without steps, turn or point), FX_R02.06 (gamepads); `docs/adr/0033` | In progress; "W3 (människa)" in `omfang.md` |
| T3 | FX_R16.15 (text size) | In progress; "W3 (människa)" in `omfang.md` |
| T4a, T4b | FX_R04.20 (collisions by mass), FX_R05.12 (ships bounce by mass); `docs/adr/0035`; telemetry N11 | FX_R04.20 in progress (loose objects in W4); FX_R05.12 test |
| T4c | FX_R15.02, FX_R15.08; the physics judge's N16 in `flyglabb.md` | F1 in section 11, fixed after this protocol was written (`docs/adr/0036`) |
| T4d | The physics judge's N18 in `flyglabb.md`; `docs/adr/0035` | Known; to be fixed when collisions are next touched |
| T5a, T5b, T5c | FX_R12.13 (a simple bot in Duel); telemetry B3, B4 and N6 | Test; B4 fixed after this protocol was written (`docs/adr/0036`) |
| A | FX_R02.05; `docs/adr/0029` | In progress |
| B | The plan's delivery for `client-gdx` (menus and display with scene2d); FX_R16.04; `docs/adr/0033` | Departure from the plan |
| C | FX_R04.20; FX_R01.03 (W4); `docs/adr/0023` | In progress |
| D | FX_R06.04.10; `docs/adr/0025`; the physics judge's N5 | Test; made precise by the builder |
| E | FX_R09.14 (fixed scale in Classic), FX_R08.11 (the zoom can be turned off); `docs/adr/0031` | Test; the figure 600 e is the builder's |
| F | FX_R14.19; `docs/adr/0031` | In progress |
| G | FX_R15.12 (a list of all material with source and licence); `docs/material.md` | In progress; only the font is left |
| H | FX_R04.15 (a hard cap for all objects), FX_R06.01 (shots inherit the ship's speed); `docs/adr/0035`; the physics judge's N14 | FX_R04.15 in progress; FX_R06.01 test |
| I | Chapter 21 of `docs/krav/kravspecifikation.md`; `docs/adr/0035`, `0021`, `0023`, `0017`; the physics judge's B4 and N24 | A precision for the customer, in `omfang.md`; the fighter's mass has been added to that list since |
| J | FX_R02.10 (protection after coming back); `assets/levels/grottan.json`; the physics judge's N2 | Question for the customer |
| K | FX_R02.10, FX_R05.12; `docs/adr/0023`, `0024`; the physics judge's N3 | Question for the customer |
| L | FX_R04.15 (soft cap); the physics judge's N8 | Question for the customer |

**What each part can close.**

| Part | Can close | Only if |
|---|---|---|
| T1 | FX_R01.04 | "Yes, all". If two people also played section 3, it is shown in play as well |
| T1 and T2 | FX_R02.06 | "Yes, all" on T1 and a working gamepad on T2, and the customer also accepts, without their own check, that four gamepads at once are shown only by tests |
| T2 | FX_R02.04 | Both steering modes tried and working |
| T3 | FX_R16.15 | "Yes" |
| G | FX_R15.12 | The font's source and licence are written down in `docs/material.md` |

No other requirement can be closed by this playtest. The rest named above are either done on tests already or have parts left for later waves.

How the answers are read:

- The plan's question 1 is confirmed only if two people have played and both said "yes". "One of us", "no", an answer from someone playing alone, and no answer all mean unconfirmed.
- The plan's sound question is confirmed by "good" or "okay" on question 2. "Yes" on question 3 covers the events there are in W3, not those that remain in FX_R15.02.
- T2 is enough for FX_R02.04 only if both steering modes were tried; the answer must say whether "turn" was. For FX_R02.06, T2 covers the number of gamepads actually tried. Without a gamepad, FX_R02.04 and FX_R02.06 stay in progress.
- T4c: "fine" confirms the fix for F1 and N16 as heard in play.
- T5b: "yes, it fought" confirms the fix for telemetry B4 as seen in play.
- Decision C cannot be seen in the game, and H can hardly be. A "yes" to C or H, or to G without checking the licence oneself, is given without the customer's own check and is written in that way (`docs/adr/0009`). D, E, F, J, K and L can be seen: D with the brake chosen, E in matches 9–10, F in every match (player 3 in sections 4 and 6, player 4 only with four players), J and L in the Cave, K after coming back.
- Telemetry's question about three or four players in the Cave (who starts alone, and whether a match is over within half a minute) needs three or four people. It is covered only if four people play section 4 and go on to a match.
- The other requirements bigger than the wave (`omfang.md`) have no question here, as in W2.
- A general "yes" or "build on" does not cover the questions.

## 10. What the builder cannot judge

- Whether the duel is fun enough for an eleventh match.
- How the sounds sound, one by one and together, and whether they can be told apart.
- How a pile of ships sounds now that quiet bumps and repeated landings are held back (N16, F1).
- How pushing and a pile of three or four look in motion, and whether people's ships ever seem stuck together (telemetry N11).
- Whether a missed crash against a ship at a wall feels wrong (N18). The builder cannot make it likely in play either: the physics judge found no misses at 300 e/s and 3 of 192 at 600 e/s, and level flight under Modern stops near 450 e/s.
- How the bot feels up close, now that it fights a ship in flight at any distance (telemetry B4).
- Whether the gamepad is found at all on this computer, and whether the buttons sit where the code thinks (`GdxGamepads.java` assumes SDL's order for a standard gamepad).
- Which keys the keyboard can hold at once.
- Whether you can tell who is who when the ships are small, and whether the splitting of the picture bothers you.
- Whether the bot and the levels feel fair, and whether the values in decision I feel right.

The author of this protocol has read the code and run the game's logic without a window (section 11), but has not started the program, seen the screen or heard anything.

## 11. For the builder: what was checked, and findings

Checked 2026-11-30 against commit `974ce11`. Nothing in the repository is changed by me except this file. While I worked, other reviewers changed `arkitektur.md`, `bilder.md`, `flyglabb.md`, `krav.md` and `telemetri.md` in this folder. I have read the new playtest questions in the working-tree versions of `telemetri.md` (G7) and `flyglabb.md` (G6) and taken them in; they were not committed when I read them.

**What changed since the previous version of this protocol, and where it is met.**

| Change | Commit or source | In the protocol |
|---|---|---|
| The bot raises its aim at a landed target and backs away when nearer than 300 e | `58466ee` | Section 5; T5; question 5 |
| Unknown actions in the settings are skipped with a warning in the log | `58466ee` | Nothing to do: there is no `~/.fysix2/settings.json` on this computer today, so the game starts on the shipped settings |
| Every level is checked as a match for four when the files are read | `58466ee` | Nothing to see; a broken level would stop the game at start, not at a duel |
| The display's weapon comes from the data | `58466ee` | The corner text still reads `Kanon (energi)`; question 4 |
| The results ignore keys for 1.5 s; a shared view with no ship in play keeps its size | `1ae9850` | Section 1; draws in section 3 |
| A ship pushing another moves both; piles of three or four no longer sink into each other | `b4aa996`–`3a8da92` | Section 4; T4a, T4b |
| Shots have their own cap, 2,100 e/s | `b4aa996` | Decision H |
| Nothing lands on a deadly wall | `b4aa996` | Matches 9–10: under Classic a ship that comes back protected and touches a wall is destroyed when the protection ends |
| The values that differ from chapter 21 are listed | `b4aa996`, `92ba40d` | Decision I |
| Things only a person can judge: N16, piles, N18 | `flyglabb.md` | T4b, T4c, T4d |
| Telemetry's questions: close to the bot, the Moon Ring, landing in the Cave, ships touching, three or four in the Cave | `telemetri.md` G7 (working tree) | Section 5 and T5; T5c; T5a; section 4 step 1 and T4a; not covered without four people |
| The physics judge's: tell the testers about N16 and the forecast line in the Cave; the customer's N2, N3, N5, N8, N14, B4 and N24 | `flyglabb.md` G6 (working tree) | T4c and section 3; decisions J, K, D, L, H and I |

**Run**, with a probe test of my own against `GameSession` and the shipped files, using a sound port that records what it is asked to play. 60 frames a second; keys as the window reports them. The first runs were in a scratch folder that another agent was also using; I ran all of it again in a fresh clone of my own at `974ce11`, with only the probe added, and got the same output line for line.

| Claim in the protocol | Outcome |
|---|---|
| Main menu; Esc does nothing; Up from `Spela` is `Avsluta` | `Spela`, `Flyglabb`, `Editor` (cannot be chosen), `Inställningar`, `Avsluta`. Esc: unchanged, no quit. Up: `Avsluta`; Enter quits |
| Two people: `Spela`, Up, Enter | `Starta`; the Twins, Modern, one match; a match with two ships |
| Esc pauses; `Avbryt matchen` | `Paus` with `Fortsätt` and `Avbryt matchen`; Down, Enter goes to the main menu |
| Matches 4 and 7: Down, Right, Up twice | The Cave, then the Moon Ring, both Modern; the match starts |
| Match 9: Down, Right, Down, Right, Up three times | The Twins, `Klassisk`, lives 3; the match starts |
| Alone: seven down, Right, five down | `Spelare 2`, `bot`, `Starta` |
| Results ignore keys for 1.5 s | Player 1 idle with one life against the bot on the Twins: `Spelare 2 vann` after 67 s. Enter at once: still the results. Enter after 1.7 s: the main menu |
| Settings: Down twice; `Tangenttestare` Up three times; `Textstorlek` eleven down | Yes; 100 % → 150 % → 100 % |
| `Styrning, spelare 3` | `Enhet` `handkontroll 1`, `Styrsätt med handkontroll` `peka dit`; Right gives `sväng`; Esc twice: the main menu |
| Section 4: the Cave, Modern, player 3 as `människa` with no gamepad | Three ships start. In the run with player 4 as well, player 3 did nothing, fell and landed on the ledge at (500, 1706), and player 1 on the floor at (500, 106); no warnings in the log |
| Section 6: `Spelare 1` `ingen`, `Spelare 2` `bot`, `Spelare 3` `människa` | Player 1's rows are then skipped, so Down from `Spelare 1` lands on `Spelare 2`. The match starts with two ships |

**Read, not run:** after a draw in a single match the results offer `Nästa match` first (`GameFlow.rows`). The setup of section 5 is the same rows as sections 4 and 6. The gamepad code (`GdxGamepads.java`) and the flight lab's way back to the menu are unchanged since `dc3eca1`, where the previous version of this protocol ran them. `SimEvent.ShipsCollided` carries `impactSpeed`. libGDX 1.14.2's library and source package contain `lsans-15.fnt` (`face="LSans"`) and `lsans-15.png`, and no licence file. Chapter 21 gives the fighter mass 100 (`kravspecifikation.md` lines 52 and 158).

**Assumed:** that full stop and comma are named `.` and `,` with a Swedish keyboard layout too. libGDX names keys by their place, and on a Swedish layout full stop and comma sit where they do on an American one.

**Not checked:** how long matches between people take. The 16 minutes assume about a minute and a half a match; bot duels average 72–133 s per level (`build/soak/rapport.md`). Whether the bot finishes a landed player 1 in the Cave in the window: `DuelLevelsTest.theBotFinishesAShipThatLandsAndSitsStillOnEveryLevel` covers it within four minutes; I have not run it.

No obstacles. Severity as the reviewers use it: obstacle (*Hinder*), flaw (*Brist*), note (*Notering*). Findings:

| No. | Severity | What | Where | Why it matters |
|---|---|---|---|---|
| F1 | **Flaw; fixed after this protocol was written** (`docs/adr/0036`: bumps under 20 e/s are not heard, and a ship landing again within a second is not heard again) | Ships lying on each other drown out the other sounds. Every `ShipsCollided` starts a crash sound and every `Landed` a landing sound, with no threshold. A pile gives 120 crash sounds and 60 landing sounds a second, the 32 voices fill, the engines (priority 4) are pushed out and shots (priority 5) are refused. Measured: four ships in the Cave, start points moved so that two or three lie on each other at the wall, player 1 alone on the far side firing for 3 s: 0 shot sounds started with two in the pile, 1 with three, against 15 without a pile. Engines playing: 0, against 4. Two ships in a duel, one dropped on the other on the open floor: the same 600 crash and 300 landing sounds in 5 s, and the pile stays. When the pile breaks up, the sounds come back (18 shots in 3 s) | `AudioDirector.java` line 130 (`ShipsCollided`, no threshold, where `Collided` on line 126 has `QUIET_CONTACT`) and line 133 (`Landed`); the physics judge's N16, which recommends the same fix | A player landing on the other in the Cave is ordinary play. Questions 2 and 3, and the plan's sound question, would be answered over it, and the engine (FX_R15.01) is silent while it lasts. Proposal: give `ShipsCollided` the same threshold as `Collided`, and do not repeat a landing while the ship stays put; a test in `AudioTest` where two ships rest on each other and a shot is still heard. Best fixed before the playtest; otherwise T4c will find it |
| F2 | Note; fixed after this protocol was written (`docs/adr/0036`: 1 of 1,000 at the same seeds) | 34 of the 1,000 soak matches end at the soak's 180 s limit, all on the Moon Ring, 26 of them duels. At `dc3eca1` the telemetry analyst had 0 of 3,340. I ran `./gradlew soak` in clones: at `974ce11` 34, with `matcher.jsonl` byte for byte the same as the one in the repository's build folder; at `58466ee` 29. So it came with the gate fixes, and the collision fixes added five. The telemetry analyst's review in the working tree finds the same, as B4, and traces it to the bot's backing away | `build/soak/rapport.md` and `matcher.jsonl`; `SimpleBot.java` (`STANDOFF`, from `58466ee`); `telemetri.md` B4 (working tree) | Modern and Classic have no time limit, so a match on the Moon Ring may drag on, against the bot or between two bots. The protocol says how to abort, and section 5 and T5 put B4 to a person |
| F3 | Note | The previous version said matches 5–7 on the Moon Ring and 8–10 in the Cave, with one Right each. The order is the Twins, the Cave, the Moon Ring, so it gave the Cave first | `GameData.DUEL_LEVELS` | Fixed here |
| F4 | Note | The game's text is Swedish only; `Språk` offers `svenska` alone. The customer has asked for English | `SettingsEditor.java`; FX_R16.06 (language in a later wave) | The protocol glosses what is on screen. Whether the game itself must be in English before then is the customer's call |
| F5 | Note | W2's playtest protocol, offered here as optional, is in Swedish | `docs/waves/W2/spelprov-protokoll.md` | The customer has asked for English; it is outside W3 |
| F6 | Note | The window's smoke test was last run at 01:53, before `58466ee` and the collision fixes | `build/smoke/rapport.md` | Proposal: `./gradlew :desktop:smoke` once before the playtest. I have not run it, since it opens a window with sound |
| F7 | Note | N18 can hardly be seen in play. Under Modern, level flight stops near 450 e/s and a fall in the Cave near 586 e/s (the judge's N8); under Classic, walls kill, so no ship lies against one | `flyglabb.md` N18 and N8 | A "no" on T4d says little. The protocol asks only that it be noted if seen |
| F8 | Note | The one-hit kill of decision H needs both ships near 1,400 e/s head-on under Classic. At 200 e/s² that is 7 s and about 4,900 e of run-up for each; the Twins' start points are about 8,200 e apart | `fighter.json` (thrust 2,200, mass 10 plus 1 of fuel); `docs/adr/0035` | Play will rarely show it; the decision rests on the explanation |
| F9 | Note | `omfang.md` says "Större än vågen (17)" above a table of 21 rows, and its list of values that differ from chapter 21 lacks the fighter's mass (the judge's N24) | `omfang.md` lines 32 and 72 | Traceability counts; decision I gives the mass here |

## 12. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W3/spelprov-anteckningar.md`.

```
Date:            Played by: (two people / alone)
Gamepad:         (make, wired or wireless / none)
1:
2:
3:
4:
5:
6:
T1:      T2:      T3:
T4a:     T4b:     T4c:     T4d:
T5a:     T5b:     T5c:
A:  B:  C:  D:  E:  F:  G:  H:  I:  J:  K:  L:
Anything else:
```

The answers are written into W3's gate report (`docs/waves/W3/grindrapport.md`, written at the gate), under "Beställarens svar" (the customer's answers), according to `docs/adr/0009`: the question and the answer word for word, the date, and where they were given. Nothing is written in beyond what the answer covers, and what is not confirmed is written as unconfirmed. Where the customer accepts something they have not seen (decisions C and H, and G unless they check it themselves), it says "without their own check". The customer is told that the answer is written in, and where.
