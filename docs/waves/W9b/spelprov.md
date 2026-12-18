# Playtest W9b: the eight Kan requirements

Everything fits in **one sitting of about an hour and a half**. The first 40 minutes are yours alone. The last 40 need **a second person**, and part 6 cannot be done without one. **A gamepad** is useful for the second person in part 6 but not needed: the keyboard works too (part 6, step 1). The short version takes about 50 minutes (see "On one page").

**All of it is optional.** The build goes on either way (`docs/adr/0037`). Anything you do not answer stays unconfirmed until you answer it. Answer in the chat whenever you like, for example "1: yes 4 4 yes, 2: 4 3 4 4 3, 3: yes yes 4 3, 4: yes no yes 4". Or write in `docs/waves/W9b/spelprov-anteckningar.md`. A form to copy is in section 12, and the signature line is in section 13.

**The build this was checked against.** Every key, row, word on screen and level fact below was read on 2026-12-18 in the code and files of commit `02a1e42a`, branch `w9b` with parts A–H merged. I did not start the game or run Gradle. The menu counts ("Right three times") are worked out from the code's lists, not pressed. If you play a later build, ask the builder first to check this protocol against it, and write that build's commit in your answers.

**Already settled, so not asked again** (`docs/adr/0111`, your answer of 2026-12-17, "ja, bygg W9b"): W9b is built now, before W9's gate, on its own branch, as the plan's section proposes. You accepted that section without checking it yourself. You may still change its human check (question P1, section 9).

## On one page

| Part | Time | Who | Requirement |
|---|---|---|---|
| 1 Start | 5 min | you | |
| 2 In the editor: a test level, a ship of your own | 25 min | you | FX_R07.03.15, FX_R07.07, FX_R11.20 |
| 3 The bots at the hardest level | 12 min | you | FX_R12.05 |
| 4 **The duel on the test level** | 15 min | you and the second person | FX_R03.14, FX_R06.11, FX_R07.03.15, FX_R07.07 |
| 5 **Bara laser** | 6 min | you and the second person | FX_R06.12 |
| 6 **A mother ship flown by two** | 15 min | you and the second person | FX_R03.13 |
| 7 Afterwards | 2 min | you | |
| 8 Questions 1–5 | 10 min | you | the gate |
| 9 Decisions A1–H5 | 15 min, any time | you | the builder's choices |

**The core (about 90 min):** parts 1–8. That answers the plan's check. The second person is needed from part 4 to part 6, about 40 minutes. They can also come first: parts 4–6 then come before parts 2–3, but part 4 needs the test level from part 2 A, so do 2 A first (10 min).

**Everything (about 2 h):** the core, the steps marked *optional*, and the decisions of section 9. The decisions can also be answered later, in the chat, without playing.

**Short version (about 50 min).** Part 1. Part 2 A steps 1–6. Part 2 B steps 1–3 and 6–8, with F5 as the flight (skip 2 C). Part 3 B only. With the second person: part 4 a–d (10 min), part 5 one match, part 6 one match. Then questions 1–5. That answers the plan's check. The decisions wait.

**What is new in W9b, in a sentence each.** The scout has side thrusters, which push it sideways and turn it a little as a side effect. A rule set `Riktad sköld` lays every ship's shield in four parts, front, left, back and right, that are knocked out one by one. A rule set `Bara laser` gives every player the laser alone, and one hit destroys a ship. Wormholes: pairs of mouths that move what goes in to the other mouth at the same speed. Walls can be made to wear away, piece by piece, by shots, blasts and ships. In Strid on `Moderskeppen`, two people of a team crew its mother ship: one steers, one aims the guns. A ship editor builds your own ship classes. The duel's bots at the hardest level now sling round planets on purpose and aim shots past or round a planet that stands in the way.

## Decided in advance

- **Questions 1–4 decide the check, and nothing else does.** They are the plan's human check for W9b (`docs/genomforandeplan.md`, "W9b De åtta Kan-kraven"), word for word: *"Två personer flyger ett moderskepp tillsammans. En spelare provar sidomotorerna, den riktade skölden, maskhålen och den förstörbara terrängen i en duell, och läget med bara laser. En skeppsform byggs i skeppseditorn och flygs. En match spelas mot botarna på högsta nivån."*
- **The scale.** Where a question asks for a number: **1** must be changed before W10; **2** poor, should be changed; **3** acceptable; **4** good; **5** as I wished.
- **The check is passed if all four hold:**
  1. **Moderskepp.** Two people crewed one mother ship together through at least one match of Strid, one at the helm and one at the guns (1 a). The helm and the guns are each rated 3 or higher (1 b, 1 c).
  2. **The duel and Bara laser.** Side thrusters, the shield in directions, wormholes and walls that wear were each tried in a duel, and a match was played under `Bara laser` (2 a–e, each "tried"). Each is rated 3 or higher.
  3. **The ship editor.** A shape was built in the ship editor, saved and flown (3 a, 3 b). The editor is rated 3 or higher (3 c).
  4. **The bots.** A duel was played against a bot at `svår` (4 a), and the bot as an opponent is rated 3 or higher (4 d).

  And for all four: nothing is named "must change before W10".
- **My reading, to change before you start if you want.**
  - "En match mot botarna på högsta nivån" is read as duels against one bot at `svår` on Tvillingarna and on Månringen. Only the duel's bots sling and bend their shots (`0119`); the bots of Strid and the other team modes do not. If you want a team match against bots as well, say so before you start.
  - "I en duell" is read as one duel on a level you make in part 2 A: Grottan with two walls that wear and a pair of wormholes. No shipped level has a wormhole or a wall that wears. The duel is best played against the second person: the bots know neither mouths nor holes (`0115`, `0116`).
  - A rule changed afterwards does not count.
- **What a "no" means:**
  - **A thing rated 1 or 2:** it becomes a value to try or a fix, and that part is played again on a later build.
  - **A thing not tried** (for example no second person): that sentence of the check stays open, and only that part is played later.
  - **A fault** (a crash, a hang, a thing that does not do what this protocol says): it becomes a fix, with a test that shows it.
- **The requirements.** FX_R03.14, FX_R06.11 and FX_R06.12 are already `klar` by their tests. Your answers may still change their values. FX_R03.13, FX_R07.03.15, FX_R07.07 and FX_R11.20 stay `pågår` until you have answered their question and signed. **FX_R12.05 needs more:** question 4 b or 4 c answered "yes", and decision H5 (section 9). None of the eight has a `manuell:` line yet (section 11, N4).
- **The decisions (section 9) decide nothing for the gate.** They become changes, values to try or proposed changes to requirements. **G1 is wanted before the gate:** the ship format 6, the rule format 2 and the level format 10 freeze at the gate, and an answer that changes them afterwards needs a new version.
- **No answer stops the build.** The W9b gate is passed only when you have answered questions 1–4 and signed section 13.

## What you need

- **The W9b build:** the checkout of branch `w9b` (the builder's folder `fysix2-w9b`, beside `fysix2`), at `02a1e42a` or later. W9's playtest build is branch `w9`, a different folder.
- **A second person** for parts 4–6, about 40 minutes. Two players share one keyboard; a third control (keyboard keys or a gamepad) is needed in part 6.
- **A gamepad** (optional), plugged in before the game starts. It is player 3 as shipped. It can also try the side thrusters on the d-pad (part 4, optional).

## What to note while you play

- **For each part:** a box to fill in stands under it. One word per line is enough.
- **Anything that crashed, hung, stuttered or looked wrong:** where, and what you had just done.

The log goes to `flygningar/spelprov-w9b.log`. Every match is saved in `flygningar/` as a recording. A recording plays back only in the build that made it.

**The screen text is in Swedish.** Below, what you see on screen is written `like this`. Distances are in the game's unit e. A fighter is 12 e across.

| On screen | Means |
|---|---|
| `Spela`, `Turnering`, `Flyglabb`, `Editor`, `Inställningar`, `Profiler`, `Eftertexter`, `Avsluta` | the main menu's eight rows |
| `Läge`, `Bana`, `Regler`, `Serie`, then per player `Spelare 1` … `Spelare 4`, `liv`, `skepp och utrustning`, `bomber` (or `missiler`) | a duel's setup rows. `Starta` is the last |
| `Regler`: `Modern`, `Klassisk`, `Bara laser`, `Riktad sköld` | the rule sets, in that order; the list wraps. **The row is shared by every mode:** a rule set chosen in a duel stays chosen in Strid |
| `människa`, `bot Bruno, lätt`, `bot Bruno, medel`, `bot Bruno, svår`, `ingen` | `Spelare 2`'s choices, Right from `människa`, in that order (with no profiles; each profile adds a step after `människa`). Seat 3's bot is Cleo |
| `jagare`, `spanare`, `bombare`, `försvarare`, then `pil (egen)` | the classes on `skepp och utrustning`, each with each piece of equipment: `efterbrännare`, `broms`, `hopp`, `sköldstöt`, `ingen utrustning`. Five steps per class |
| `Sidomotor vänster`, `Sidomotor höger` | the side thrusters' keys, in `Inställningar`, `Styrning, spelare N` |
| `Skrov 80   Sköld F 50 V 50 B 50 H 50` | the HUD under `Riktad sköld`: front, left (vänster), back (bak), right (höger) |
| `Rorsman på Västra, fart …`, `Skytt på Västra` | the crew's display in part 6 |
| `Seghet` | a wall's toughness in the editor: what each 16 e piece takes before it breaks off; 0 for a wall that does not wear |
| `Maskhål`, `Par`, `Radie` | the wormhole tool, a mouth's pair and its radius |
| `Skepp`, `Börja från`, `Namn`, `Spara skeppet` | the ship editor's tool and page |

**The keys as shipped.**

| | Spelare 1 | Spelare 2 |
|---|---|---|
| Turn, gas, turn to the motion | ← → ↑ ↓ | A D W S |
| Fire, second weapon, equipment | `.` `-` `,` | L-Shift, R, Q |
| **Side thrusters left, right** | **O, P** | **Z, C** |
| Tether (`Vajer`) | Enter | F |

Player 3 is the first gamepad: the left stick points, RT gives gas, A or RB fires, the d-pad's left and right are the side thrusters. If a key seems to do nothing, `Inställningar`, `Tangenttestare` shows what the game reads.

## 1. Start (5 min)

1. Make sure the screen is awake and the sound on. Plug in the gamepad, if you have one.
2. In the W9b folder, run:

   ```
   mkdir -p flygningar && ./gradlew run 2>&1 | tee -a flygningar/spelprov-w9b.log
   ```

3. In the menus, Up and Down choose a row, Enter picks it, and Esc goes back. Left and Right change a row's value.
4. **Check the new keys.** `Inställningar` (Down four times from `Spela`). Go Down to `Styrning, spelare 1` and press Enter. The rows `Sidomotor vänster` and `Sidomotor höger` should read `O` and `P`. A settings file from before W9b gets them only if no player already used those keys. If a row reads `–` or another key, press Enter on it and then the key you want. Esc. Do the same for `Styrning, spelare 2`: `Z` and `C`. Esc to the main menu.

## 2. In the editor (25 min, alone)

### A. The test level: Grottan with walls that wear and a pair of wormholes (10 min)

1. `Editor` (Down three times from `Spela`).
2. In the list at the top right, choose `levels/grottan.json` and click `Öppna`. The status line says it is open (`Öppnade …`). Grottan is a cave where everything falls down. Players 1 and 2 start low, at its west and east ends. A broad pillar rises from the floor between them, and a thin shelf lies across the middle above it.
3. **Two walls that wear.** Take the tool `Välj` (V). Click the pillar (`pelaren`, 400 e thick). Its panel shows the material's `Studs`, `Friktion`, `Skada` and `Seghet`. Type `25` in `Seghet` and press Enter. Then click the shelf (`hyllan`, 100 e thick) and give it `Seghet` 25 too. Leave the walls round the cave as they are: with them the walls that wear cover more than the 16 384 squares allowed, and the check says so.
   - *What 25 means:* the cannon (10 a shot, 6 shots a second) breaks a 16 e piece with its third shot. A hole through the shelf takes about 4 s of fire on one line, through the pillar about 13 s. A bomb wears a crater.
4. **A pair of wormholes.** Take the tool `Maskhål` (its button, or `.`). Click once in open space low on the west side of the pillar, at about x 2400, y 800. Click once in open space east of the pillar, above its top, at about x 4600, y 2200. The second mouth pairs itself with the first: the panel's `Par` names the other. Each has `Radie` 40. You can type `x` and `y` in the panel instead of clicking.
   - Look at `Fel och varningar`. A mouth with too little room round it, or a mouth without a pair, is named there. Move it, or click again.
5. *Optional, for decision D2:* take `Löst föremål` (A) and click once in open space about 150 e from the west mouth. You can tow it into the mouth in part 4.
6. **Save it.** Type `prov-w9b` in the field beside `Spara som egen`, and click `Spara som egen`. The status line should end `Spelet erbjuder den nu.` If it ends `… när felen är rättade`, see `Fel och varningar`. In the duel's list the level is called **`Grottan (egen)`**: a copy keeps the level's own name, whatever you typed (section 11, N2).
7. **F5** (`Provspela`) and fly alone for a minute: through a mouth, and shoot at the shelf. Esc comes back.

```
Saved and offered: (yes / no)   problems shown: …
Wormhole tool and fields easy: …   Seghet field clear: …
```

### B. A ship of your own (12 min)

1. Take the tool `Skepp` (the last button of the toolbar, or `,`). The canvas shows a ship class large: its outline, the circle it collides with, the circle its corners may reach, its centre and its nose to the right. The page starts as a copy of `jagare` named `mitt-skepp`.
2. *Optional:* in `Börja från`, choose another class to start from. A copy keeps that class's weapons and equipment, which the page does not offer to change (decision G3). A copy of `spanare` also keeps its side thrusters, unseen on the page (N1).
3. Type a name in `Namn`, for example `pil`: letters, digits, `-` and `_`. Change some values: `Svängfart`, `Motorkraft`, `Massa`, `Skrov`. **Keep `Radie` at 9.9 or less:** a larger ship cannot start on Vågbrytaren, so saving it is refused (decision G8).
4. **The shape.** Each corner is `Hörn N:` with `x` (forward along the nose) and `y` (to the left), in e. Pull the nose out. `Lägg till hörn efter` puts a corner halfway along the next side; move it. `Ta bort` removes one, down to three. Corners are moved by numbers, not by the mouse (decision G2).
5. **A fault, on purpose.** Give one corner an `x` of three times the radius. It turns red on the canvas, and `Fel och varningar` names the fault in the format's words. Put it back.
6. Press Esc to leave the field last typed in, then **F5**: you fly your class on the test level. Esc comes back.
7. Scroll to the end of the page and click `Spara skeppet`. The status line says `Skeppet är sparat som …`.
8. Esc leaves the editor for the main menu. The game reads your class as you leave.

```
Built and saved: (yes / no)   refused once, and why: …
Page clear: …   numbers for corners enough: …   flies as its values say: …
```

### C. Fly it in a duel (3 min)

`Spela`. `Läge` `Duell`, `Bana` `Tvillingarna`. On `Spelare 1`'s row `skepp och utrustning` (from `jagare, efterbrännare`), press Left once: `pil (egen), ingen utrustning`. Left again steps through its equipment. On `Spelare 2` press Right twice: `bot Bruno, medel`. `Starta`. Fly two or three minutes.

Watch the medium bot as well: it often falls round a planet and earns the sling by chance. That is the comparison for part 3.

```
Own class in a duel: 1-5 …   told apart from the game's ships: …
```

## 3. The bots at the hardest level (12 min, alone)

**What is new (from `0119`).** A bot at `svår` in a duel now chooses a sling. When a planet that stands still lies on its way to you, it heads for a pass round it and comes out faster. It also searches for a shot that passes close by a planet's rim where its straight shot would hit the planet, and holds its fire when it finds none. `lätt` and `medel` do neither on purpose. Every level still slings by chance now and then, and every level still fires into a planet at times: `svår` 4 % of its shots, `medel` 6 % (the requirements audit's measure). A shot that curves right round a planet onto you is rare: 2 in 64 duels of the builders' series.

### A. Tvillingarna: the sling (5 min)

On `Spelare 1`'s `skepp och utrustning`, Right until `jagare, efterbrännare`. On `Spelare 2` press Right once: `bot Bruno, svår`. `Bana` `Tvillingarna`, `Regler` `Modern`. `Starta`.

The bot starts in the far corner. The line to you passes both planets. **Watch the first 20 seconds:** it should swing round the nearer planet on purpose, closer than a medium bot does (about 460 e from the planet's centre, against 580–790 e), and come out with its speed raised. Then play the duel out.

### B. Månringen: shots round the planet (5 min)

`Bana` Right twice from `Tvillingarna`: `Månringen`. `Starta`. You start north, the bot south, the large planet between you. Keep the planet between you, within about 1 800 e of the bot (its gun's reach). Where its straight shot would hit the planet, `svår` should fire a shot that passes the planet's rim, or hold its fire.

*Optional (2 min):* the same against `bot Bruno, medel` (Left once on `Spelare 2`), for comparison.

```
Saw it sling on purpose: (yes / no / cannot tell)   in the first 20 s on Tvillingarna: …
Saw shots past the rim, or held fire: (yes / no / cannot tell)
As an opponent 1-5: …   harder than medel: …   fair: …   crashed into a planet: …
```

## 4. The duel on the test level (15 min, with the second person)

`Spela`, `Läge` `Duell`. Set:

- `Bana`: Right until `Grottan (egen)`. Your own levels come after the five shipped ones.
- `Regler`: Left once from `Modern`: `Riktad sköld`.
- `Spelare 1` (you), `skepp och utrustning`: Right five times from `jagare, efterbrännare`: `spanare, efterbrännare`. **Only the scout has side thrusters.** Its second weapon is `missiler`.
- `Spelare 2` (the second person): Right until `människa`. They keep `jagare, efterbrännare`, with bombs on R.
- Without a second person: `bot Bruno, medel`. It ignores the mouths and the holes.

`Starta`. Then try each, in any order:

**a. Side thrusters** (FX_R03.14). Tap O and P, then hold one. The scout is pushed sideways and its nose turns a little the same way. Once you let go, the turn dies away over half a second. Steer against it with the arrows. Exhaust blows out of the side away from the push. Hold O for one second without steering: the nose turns more than half a round. Dodge a shot sideways.
- Is the turn felt as a side effect you correct, or does it take over? (decisions A1, A2)
- *To notice:* tap the turn key the same way while the thrusters turn you. A small turn (about 16°/s) can linger, and build back up over a second. Does it bother you? (left to this check by the flight lab, `0112`)
- *Optional, with a gamepad:* seat 3 as `människa` in the scout, side thrusters on the d-pad's left and right.

**b. The shield in four parts** (FX_R06.11). Four arcs round each ship, one per side, each as bright as its part is full. The HUD reads `Skrov 80   Sköld F 50 V 50 B 50 H 50`. Let the other ship hit one side until that part is gone: its arc disappears, and the next hit there goes into the hull. Turn the full side toward the fire. A part that has been knocked out is the first to recharge.
- Can you tell a worn part from a full one at a glance, in play? At far zoom? Do the four full arcs look like a dashed ring? (left to this check by the image review, `0114`)

**c. Wormholes** (FX_R07.03.15). Each mouth is three white rings. Fly into one: you flash at both mouths and come out of the other on its far side, moving the same way at the same speed. Go in from different angles, and fire a shot through. Let the second person go through while you watch.
- Did you see where you would come out? Did coming out read as flying through, or as a jump? (decisions D1, D4)
- *Optional:* tow the loose object of 2 A step 5 (Enter, `Vajer`) and fly through a mouth: the tether snaps. (D2)

**d. Walls that wear** (FX_R07.07). The pillar and the shelf are drawn with a faint dot in each piece. Shoot a hole through the shelf and fly through it. Let the second person bomb the pillar (R): a crater. Fly into a wall that wears, hard. A piece that breaks off throws sparks in the wall's colour.
- Can you tell from the picture that a wall wears? Is the pace right? Are 16 e pieces the right grain? (decisions E2, E3, E5)

**e.** *Optional:* swap: the second person takes `spanare`, you `jagare`, one more round.

```
Opponent: (the second person / bot medel)
Side thrusters 1-5: …   turn too much / right / too little: …   lingering turn bothers: …
Shield in parts 1-5: …   worn part read at a glance: …   at far zoom: …   dashed ring: …
Wormholes 1-5: …   saw where it leads: …   read as flying through: …   tether: (snapped / not tried)
Walls that wear 1-5: …   read as wearing: …   pace: …   grain: …
```

## 5. Bara laser (6 min, with the second person)

`Regler`: Left once from `Riktad sköld`: `Bara laser`. `Bana`: Right until `Tvillingarna` (the list wraps). `Spelare 1`: Left five times, back to `jagare, efterbrännare`. `Serie`: Right twice from `en match`: `först till 3`. `Starta`.

Every ship carries the laser alone, whatever its class, and one hit by a shot destroys it. The laser fires once every two seconds. The HUD names the laser. The `bomber` row is still offered and does nothing (`0113`). A ramming, a wall or a planet hurt as before.

- Is one hit, one kill, fun? Does the laser's slow charge suit it?
- *Optional:* one match against `bot Bruno, svår` on `Månringen`. The bot fires the laser only when its nose lines up with you, so it may hesitate (`0113`).

```
Bara laser 1-5: …   charge suits it: …   against the bot (optional): …
```

## 6. A mother ship flown by two (15 min, with the second person)

**Who is where.** In Strid on `Moderskeppen`, the first two people of a team, in seat order, crew its mother ship: the first at the helm, the second at the guns. Bots never crew. Team places alternate, so **seats 1 and 3 are one team** (red), and seat 2 must be played, by a person or a bot, for seat 3 to be on seat 1's team. The other team's mother ship is the computer's.

1. **The gunner's controls.**
   - *With a gamepad:* nothing to do. Player 3 is gamepad 1. The left stick points the aim; A or RB fires.
   - *Without:* `Inställningar`, `Styrning, spelare 3`, Enter. On `Enhet` press Left once: `tangentbord`. Then Enter on `Sväng vänster` and press G, on `Sväng höger` press J, on `Skjut` press H. Those keys are free as shipped. Esc twice. The keyboard gunner turns the aim with G and J.
2. **The setup.** `Spela`. `Läge`: Right five times from `Duell`: `Strid`. `Bana`: Right three times from `Dubbelstjärnan`: `Moderskeppen`. `Regler`: Right twice from `Bara laser`, which wraps to `Modern`. Keep `Mål` `först till 3 poäng`, or set `Tid` to `5 min` (Right once from `3 min`) for a longer match. Keep `Skepp` `4` and `Lag` `två lag`.
   - `Spelare 1`: `människa` (you, the helm).
   - `Spelare 2`: Right until `bot Bruno, medel`.
   - `Spelare 3`: Right once from `ingen`: `människa` (the second person, the guns).
   - `Spelare 4`: `ingen`.
3. `Starta`. The display reads `Rorsman på Västra, fart …` and `Skytt på Västra`. The ship's outline is in the helm's colour, and the gunner's aim is a line from its centre past its edge.
   - **The helm:** ← → turn the ship at its class's rate. ↑ is a throttle, not a push: held, the ship goes to its top speed; let go, it slows to a stop. If the engine part is shot off, the ship drifts.
   - **The guns:** one aim for all turrets. Each turret turns toward it within its own view and fires while fire is held.
   - When Västra breaks up, both of you come back in fighters of your own after the usual wait, and the other team scores a point for each of you.
4. Play a match. *If time:* swap seats (the helm's person moves to seat 3's controls) and play again.
5. *Optional, for decision F8 (2 min):* the same with people in seats 1 and 2 and seat 3 `ingen`. Each of you is then alone at the helm of your own team's mother ship.

```
Who was where clear: (yes / partly / no)
Helm 1-5: …   throttle or push: …   Guns 1-5: …   one aim for all: …
Losing the ship and coming back: …   scoring: …   shots in the computer's red: …
```

## 7. Afterwards (2 min)

- **Player 3's controls:** if you changed them, set `Styrning, spelare 3`, `Enhet` back to `handkontroll 1`.
- **Your own files.** The test level is `~/.fysix2/banor/prov-w9b.json`, your class `~/.fysix2/skepp/pil.json` (or the name you gave). Keep them for a later build. **If you will play W9's playtest build afterwards,** remove the level first, with the game closed: `rm ~/.fysix2/banor/prov-w9b.json`. W9's build cannot read a level of format 10, and will name it in its main menu as `En egen bana gick inte att läsa`. It does not read ship files, and it ignores the side thrusters' keys in the settings.

## 8. Questions

**The check.** Answer these first. Questions 1–4 decide it.

1. **A mother ship flown by two** (FX_R03.13, part 6). a Two people crewed it through a match (yes / no). b The helm, 1–5. c The guns, 1–5. d Did each know where they sat and what they steered (yes / partly / no)?
2. **The duel and Bara laser** (parts 4 and 5). For each: tried (yes / no), and 1–5.
   a side thrusters (FX_R03.14); b the shield in four parts (FX_R06.11); c wormholes (FX_R07.03.15); d walls that wear (FX_R07.07); e `Bara laser` (FX_R06.12).
3. **The ship editor** (FX_R11.20, part 2 B–C). a A shape built and saved (yes / no). b Flown (yes / no; in a duel, or by F5 only). c The editor, 1–5. d The class you built, as it flew, 1–5.
4. **The bots at the hardest level** (FX_R12.05, part 3). a A duel played against `svår` (yes / no). b Saw it sling on purpose (yes / no / cannot tell). c Saw it aim past a planet's rim, or hold its fire (yes / no / cannot tell). d As an opponent, 1–5. e Harder than `medel` (yes / no / cannot say)?
5. **Open question.** Of the eight, which would you change first, and how?

For any of 1–4, also say if something **must change before W10**.

## 9. Decisions you can give at any time

These are every question the decision notes `0111`–`0119` leave to you, in their own order. None stops the build. None decides the gate. Answer any by its number. The ones marked **before the gate** touch a format that freezes at the gate.

**P. The plan (`0111`)**

| No. | The question, in short |
|---|---|
| P1 | The plan's section "W9b De åtta Kan-kraven" is the builder's proposal, which you accepted without checking it yourself. `0111` leaves you free to change its human check at this gate. Is the check (the four sentences above) the right one? (W9's protocol asks the same as its decision 12.17.) |

**A. Side thrusters (`0112`)**

| No. | The question, in short |
|---|---|
| A1 | FX_R02.01 says a turn stops within 0.05 s, with no rotational inertia by default. The side thrusters' turn dies away over the scout's 0.5 s; the pilot's own turn still stops in 0.05 s. The builder reads "som förval" as allowing this, since it comes only when the side buttons are used. Your reading too? |
| A2 | Are the scout's values right in the hand: force 650, acting 1 e ahead of the centre, settling in 0.5 s? |

**B. Bara laser (`0113`).** `0113` has no questions for you. Its choices, which you may change (my list, not `0113`'s):
- B-a: a rule set, playable in every mode with a choice of rules, not a mode of its own;
- B-b: "alla" means all the players; the computer's ships and turrets keep their weapons, but one hit destroys them too;
- B-c: the setup still offers bombs, which then do nothing.

**C. The shield in four parts (`0114`)**

| No. | The question, in short |
|---|---|
| C1 | **Before the gate.** A rule set, as built, or a class's? No value the builder found let a class with it keep FX_R03.04's balance (35–65 %). Under the rule set the classes are out of balance (the bomber takes 17.5 % against the defender): should the band hold there too? |
| C2 | Should each part hold the class's whole shield, as built, so that four parts hold four times as much? Or should the class's shield be split over the parts? |

**D. Wormholes (`0115`)**

| No. | The question, in short |
|---|---|
| D1 | Should a thing come out at the far side of the pair, as built, or at the near side, as if the pair were one mouth seen from the other end? |
| D2 | Should a tether snap at a mouth, as built, or go through with its ends? |
| D3 | Should the computer's pilots use wormholes? Today they fly as if there were none. |
| D4 | Should a level show which mouth leads to which? Today nothing does, and mouths are not on the map. |

**E. Walls that wear (`0116`)**

| No. | The question, in short |
|---|---|
| E1 | Should every wall of a shipped level wear, some, or none? Today none does; a level chooses wall by wall. |
| E2 | Is a 16 e piece the right grain, or should holes be coarser or finer? |
| E3 | Should a blast wear only what it sees of the wall's face, or a crater, as now? |
| E4 | Should the wall's damage factor (`Skada`) also make it harder to wear, or is `Seghet` alone right? |
| E5 | Should a ship or a stone that breaks a piece go on through where it was, rather than bounce off it, as now? |

**F. A mother ship flown by two (`0117`)**

| No. | The question, in short |
|---|---|
| F1 | Should the crew be chosen in the setup, rather than the first two people of a team taking the posts by themselves? |
| F2 | Should the helm's thrust be a throttle, as now, or a push, as a fighter's? |
| F3 | Should the gunner aim all turrets as one, as now, or each turret by turns? |
| F4 | What should losing a crewed mother ship score? Now a point to the other team for each crew member; the computer's mother ship scores nothing. One point for the ship instead, or more? |
| F5 | Should the other team's bots and missiles go after a crewed mother ship first? |
| F6 | Should a crew member be able to leave the ship in a fighter of their own? |
| F7 | Two people share a team's ship from seats 1 and 3, as team places alternate. Clear enough, or should the setup group the seats by team? |
| F8 | On a level with mother ships, should one person alone on a team go aboard at all, or fly a ship of their own and leave the mother ship to the computer? |
| F9 | A crewed ship's turrets fire in the computer's red, and the radar shows it as any mother ship. Should the crew's shots and ship be marked in their colours? |

**G. The ship editor (`0118`)**

| No. | The question, in short |
|---|---|
| G1 | **Before the gate.** Is 1.5 times the radius the right reach for an outline, and 24 corners enough? Or should the radius follow the outline by itself? |
| G2 | Should corners also be moved with the mouse on the canvas? |
| G3 | Should a class's weapons, equipment and magazines be chosen in the ship editor too? |
| G4 | Should the editor bound the values to ranges of their own, so that an own class cannot be far stronger than the game's? |
| G5 | A bot in a seat flies the class chosen for it, own ones included. Should the bots of a team mode's free places, or the computer's ships, fly own classes too, and should own classes be offered in missions? |
| G6 | Is the name enough as the class's name in the menus, or should a class have a display name of its own? |
| G7 | A recording of a match with an own class that has changed since is refused. Should it rather be warned of and played? |
| G8 | A class of radius 9.97 e or more cannot start on Vågbrytaren, so the editor refuses to save it. Should it be saved and offered on the levels it can play, or should the levels make room? |

**H. The bots (`0119`)**

| No. | The question, in short |
|---|---|
| H1 | Should the computer's ships in Vågor and the missions also sling and bend their shots at the hardest level, or, as now, only the duel's bots and the named opponents? |
| H2 | The game's aerobatics count a curved shot only when gravity has turned it 30° or more, which the shipped duel levels rarely allow with the cannon (at most 11° past Tvillingarna's planets, 16° past Månringen's). The bot's searched shots there mostly pass the rim, turned a few degrees. Is a shot bent round or past a planet onto its target what you meant, or should the bot seek the 30° shot? |
| H3 | Should the hard bot sling also under `Klassisk`, which gives no sling bonus? Now it does. |
| H4 | Should the hardest level always hold its fire rather than fire into a planet, or keep firing to keep the target dodging? |
| H5 | **Decides FX_R12.05's status.** The plan asks for curved hits in a measured series of bot matches. The series shows the bot aiming by its search and hitting while it does, but its hits round a body are 2 grazes in 64 duels. May the purpose-built scene's hits round a planet (`BotTricksTest`) stand in for that, or should the series show more before the requirement is `klar`? |

**Left to this check by the reviews, not asked as questions.** They are in parts 4 a and 4 b. A note on any of them is welcome: the lingering turn after a tap of the turn key (`0112`); how faint a worn shield part is, and whether the full arcs look like a dashed ring (`0114`); a pair of mouths and a ship just out stacking at far zoom, the exit's flash under the ship, and the `.` key being easy to miss (`0115`).

## 10. Where each requirement is met

| Requirement | Status now | Part | Question | What moves it |
|---|---|---|---|---|
| FX_R03.13 mother ship by two | `pågår` | 6 | 1 | your answer and signature, and a `manuell:` line |
| FX_R03.14 side thrusters | `klar` (tests) | 4 a | 2 a | already `klar`; A1–A2 may change values |
| FX_R06.11 shield in directions | `klar` (tests) | 4 b | 2 b | already `klar`; C1–C2 may change it |
| FX_R06.12 Bara laser | `klar` (tests) | 5 | 2 e | already `klar` |
| FX_R07.03.15 wormholes | `pågår` | 2 A, 4 c | 2 c | your answer and signature, and a `manuell:` line |
| FX_R07.07 walls that wear | `pågår` | 2 A, 4 d | 2 d | your answer and signature, and a `manuell:` line |
| FX_R11.20 ship editor | `pågår` | 2 B–C | 3 | your answer and signature, and a `manuell:` line |
| FX_R12.05 bots sling and curve | `pågår` | 3 | 4 | your answer with 4 b or 4 c "yes", H5, your signature, and a `manuell:` line |

## 11. For the builder: what was checked, and findings

**What only a person can judge.** I have not started the game. Nothing here was seen or flown by me. Whether the side thrusters' turn feels like a side effect; whether the shield's arcs read in play; whether a wormhole reads as flying through; whether walls wear at a pace that is fun; whether two people can crew a mother ship together; whether the ship editor serves its purpose; whether the hard bot is seen to sling and aim round planets. The decision notes say the same of themselves: no one has flown any of it by hand.

**Read, at `02a1e42a`:**
- `docs/genomforandeplan.md` (W9 and W9b), `CLAUDE.md`, my role file, and `docs/waves/W9/spelprov.md` for form;
- `0111`–`0119` whole;
- `docs/krav/krav.yaml`, the eight W9b requirements;
- `assets/text/sv.json` (setup, settings, controls, HUD, editor, ship page), and `assets/text/names/en.json` and `en.json` for the new names;
- `assets/data/settings.json` (the shipped keys), `assets/data/rules/*.json`, `assets/data/ships/{fighter,scout,bomber,defender}.json`, `assets/data/weapons/*.json`, `assets/data/personalities.json`, `assets/data/editor/defaults.json`;
- every shipped level's name, modes, wormholes, walls that wear and mother ships (by a script), and Grottan's, Tvillingarna's, Månringen's and Moderskeppen's walls, bodies and start points;
- in `client-core`: `DuelSetup` (the rows, the modes' order, the seats' choices and defaults, the loadouts, the shared rules row), `GameData` (the levels' and rule sets' order), `GameFlow` (the main menu, settings and controls screens, own levels and ships, bot names), `SettingsEditor` (the rows), `InputMapper` (the gamepad's layout; unknown action names ignored), `EditorModel` (the file list, `saveAsOwn`), `ShipTool`, `EditorSession` (the tools' order);
- in `editor-core`: `ShipDocument` (`create`, `VALUES`); in `client-gdx`: `EditorScreen`, `PropertyPanel` (Enter commits a field);
- `git diff w9 HEAD` of `FormatVersion` and of `assets/text/sv.json`'s notices in `w9`, and `w9`'s `InputMapper`, for section 7.

**Not done:** the game was not started, no Gradle task was run, no test was run, no image was looked at. The menu counts and the editor's steps are read in the code, not pressed. The wormholes' places in 2 A are judged by the level's coordinates against the room the check asks for (radius 40 plus the largest ship's radius from every wall), not by the check itself.

**Findings:**

- **N1. An own class started from the scout keeps its side thrusters, which the page neither shows nor changes.** **Notering.**
  - *What:* `ShipDocument.create` (`editor-core/.../ShipDocument.java:74–85`) copies every field of the class started from. The page edits only `ShipDocument.VALUES` and the corners. `0118` says a class keeps "the weapons, equipment and magazines" of the class it started from, and does not name the side thrusters.
  - *Why it matters:* a player who starts from `spanare` gets side thrusters without knowing, and a radius below their offset of 1 e is refused in words the page does not explain. Belongs with G3.
- **N2. A copy of a shipped level keeps the shipped level's name.** **Notering.**
  - *What:* `EditorModel.saveAsOwn` (`client-core/.../EditorModel.java:1399–1410`) takes the typed name only for a level still named as the new level. Grottan saved as `prov-w9b` writes `banor/prov-w9b.json` but shows as `Grottan (egen)` in the duel's `Bana` row. `0116`'s "How to try it" says "save the level under a name of its own, and choose it in the duel's list".
  - *Why it matters:* the customer looks for the typed name and does not find it. The protocol says what to look for (2 A step 6).
- **N3. No shipped level has a wormhole or a wall that wears, and four notes give no route to try their part.** **Notering.**
  - *What:* the script over `assets/levels/*.json` finds no `wormholes` and no wall with `toughness` above 0. `0112`, `0113`, `0114` and `0115` have no "How to try it". `0115` does not say that a wormhole is only seen on a level the player builds; `0116` does (question E1). `0113` has no "Questions for the customer".
  - *Why it matters:* the duel of the check needs a level made in the editor (part 2 A, 10 minutes), or one the builder prepares. I listed `0113`'s choices as B-a to B-c, marked as mine.
- **N4. None of the eight W9b requirements has a `manuell:` line, and there is no W9b gate report yet.** **Notering.**
  - *What:* `docs/krav/krav.yaml` gives FX_R03.13, FX_R07.03.15, FX_R07.07, FX_R11.20 and FX_R12.05 `pågår`, and FX_R03.14, FX_R06.11 and FX_R06.12 `klar`, all without `manuell:`. `docs/waves/W9b/grindrapport.md` does not exist at `02a1e42a`.
  - *Why it matters:* a signature here moves none of the five until the builder adds `manuell:` pointing to the gate report. The three that are `klar` are still in the plan's human check; a "no" on 2 a, 2 b or 2 e would leave a `klar` requirement with a failed check.
- **N5. The rule set chosen in one mode carries into the next.** **Notering.**
  - *What:* `DuelSetup` keeps one `rules` field for every mode but Uppdrag (`DuelSetup.java:1070–1076`).
  - *Why it matters:* after parts 4 and 5, Strid would start under `Bara laser`, under which the mother ship's crew would die to one hit. Part 6 step 2 sets it back to `Modern`. No note promises otherwise; this is for the protocol, not a fault.

## 12. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W9b/spelprov-anteckningar.md`.

```
Date:              Build (commit):              Computer, screen:
Second person:     yes / no              Gamepad (make), or keyboard gunner:
Readings of "Decided in advance" (as written, or changed to: …):

1:   a …  b …  c …  d …
2:   a tried … 1-5 …   b tried … 1-5 …   c tried … 1-5 …   d tried … 1-5 …   e tried … 1-5 …
3:   a …  b …  c …  d …
4:   a …  b …  c …  d …  e …
5:
Must change before W10:
Decisions (the number, then the answer; leave out what you do not want to answer):
  P1 …   A1 …   C1 …   G1 …   H5 …
Anything else:
```

## 13. Signature

This is the human check for W9b in `docs/genomforandeplan.md`: *Två personer flyger ett moderskepp tillsammans. En spelare provar sidomotorerna, den riktade skölden, maskhålen och den förstörbara terrängen i en duell, och läget med bara laser. En skeppsform byggs i skeppseditorn och flygs. En match spelas mot botarna på högsta nivån.*

**Not signed.** Nothing in this protocol is approved.

```
Answered and signed by the customer: ______________________________

Date: ______________     Answers given in: (the chat / spelprov-anteckningar.md)
```

Only you sign. If you answer in the chat, the builder copies your words here and into the gate report when it exists, as `docs/adr/0009` says, and tells you where.
