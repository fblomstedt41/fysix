# Playtest W9: sound, feel, the package and Flykten

You can do most of it **alone**. Part 5 needs **a second Mac** with Apple silicon and no Java installed. Part 8 D needs **a second person** for five minutes. The first half of part 9 needs **a person with impaired colour vision**. The core takes about an hour and a half and is all the gate needs. Everything takes a little under three hours. It splits into two sittings (see "On one page").

**All of it is optional.** The build goes on either way (`docs/adr/0037`). Anything you do not answer stays unconfirmed until you do. Answer in the chat whenever you like, for example "1: 4, 2: yes 3, 3: 4/3/4, 6: yes yes yes yes no pad". Or write in `docs/waves/W9/spelprov-anteckningar.md`. A form to copy is in section 16, and the signature line is in section 17.

**The build this was checked against.** Every key, row, word on screen and level fact below was read on 2026-12-11 in the files and code of commit `f37d628`, and checked again on 2026-12-16 against commit `226b2d88`, the tip of branch `w9`. The commits between them change no file under `assets/`, no screen text, no menu row and no key. What a player sees changed in three ways: the teams' marks (4.5, 8 E), the team bots' tasks (8 E), and heaps at rest (4.6). I did not start the game, build the package or run Gradle. If you play a later build, ask the builder first to check this protocol against it, and write that build's commit in your answers.

**Checked again on 2026-12-19, after the merge.** On your word "slå ihop allt" everything built now lies in the one folder `fysix2`, on the branch `main` (`docs/adr/0122`). That is where you play, and the build is `main` at `76fffde8`, which also holds wave W9b. I read this protocol against it, by reading and `git` only: every menu route and count, every word on screen, every key and every level fact below still holds, but for one count (the team levels that play `pursuit` are now six). W9b adds rows, choices and tools beside the ones named here; the notes marked *W9b* say where you meet them. The last section lists what was read and changed.

**Checked again on 2026-12-20 against `54062671`, after the new look (`0123`–`0129`).** Routes, keys and counts hold. What is drawn changed; see the paragraph under "The screen text is in Swedish" and part 6 B. This was done by reading (`docs/waves/W9/spelprov-utseende.md`), but for the settings in the small window, which the builder looked at in a probe on `main` at `54062671`: they stand in panels only at 1280 × 720 and 100 % (part 6.5).

**W9b is in this build too. None of it is asked here** (it has its own protocol, `docs/waves/W9b/spelprov.md`, signed after this one, `0120`). What you may meet while you judge W9:
- **The row `Regler`** in the match setup has four choices, not two: `Modern`, `Klassisk`, `Bara laser`, `Riktad sköld`. No part below changes it. Leave it at what it shows (`Modern` in a duel). Under the two new ones the game plays differently: one laser hit destroys a ship, or the shield lies in four parts.
- **Strid's `Bana` list** ends with a new level, `Moderskeppen`. There the people of a team go aboard a mother ship instead of flying their own ships. Keep `Dubbelstjärnan` (the first) where this protocol says Strid.
- **The bot at `svår`** now slings itself round planets in a duel and bends its shots round them, in a duel and in the team modes (`0119`). `lätt` and `medel` choose neither. This protocol uses `medel` (2 A), and the team modes' bots fly at `medel` (8 E).
- **Side thrusters.** `Styrning, spelare 1` to `4` each have two more rows, `Sidomotor vänster` and `Sidomotor höger` (as shipped O and P for player 1, Z and C for player 2, and the d-pad's left and right on a gamepad). Only the class `spanare` has them.
- **The editor** has two more tools: `.` (`maskhål`) and `,` (`skepp`). `,` shows a ship class in place of the level; V brings the level back. A wall's panel has one more row, `Seghet`.
- **Your own ship classes,** if you have saved any in the editor, come last on a player's ship row as `… (egen)`.

**Already settled, so not asked again** (`docs/adr/0107`, your answers of 2026-12-11): the five menu and text requirements are yours; **the headings are in Audiowide and the long texts in Titillium Web (`0123`, replacing `0107`'s answer 2: Audiowide is your "typsnitt 5" of 2026-12-20; keeping Titillium Web for long texts is the builder's choice)**; the ghost is kept per profile; the slowdown happens with one person at the screen and never with fewer flashes; Flykten was made a little easier; Belägringen got a body. This protocol asks only what those answers left open: how each thing sounds, looks and feels.

## On one page

| Part | Time | Who | |
|---|---|---|---|
| 1 Start | 5 min | you | |
| 2 **Sound and music** | 20 min | you | **decides the gate** |
| 3 **Flykten** | 15 min | you | **decides the gate** |
| 4 **The picture in motion** | 15 min | you | **decides the gate** |
| 5 **The package on another Mac** | 20 min | you, a second Mac | **decides the gate** |
| 6 Menus and text | 15 min | you | requirements |
| 6 B The new look | 20 min | you | requirements |
| 7 Belägringen's moon | 12 min | you | optional |
| 8 Decor, looks, the ghost, panes joining, Håll zonen with bots | 35 min | you; a second person for D | optional |
| 9 Colour vision and fewer flashes | 10 min | a person with impaired colour vision, for A | optional |
| 10 Questions | 10 min | you | |

**Sitting 1 (about 100 min, at the builder's computer):** parts 1, 2, 3, 4, 6, 6 B and the questions for them.
**Sitting 2 (about 80 min):** part 5 on the second Mac, then parts 7, 8 and 9 on either computer.

**The core (about 85 min):** parts 1–5 and questions 1–8.

**Short version (55 min).** Part 1, part 2 A (the duel only), part 3, part 5, then questions 1–4, 6 and 7. That answers the plan's check, but not the picture (question 5).

**What is new in W9, in a sentence each.** Style B, made for the glow: eight colours, glow in two steps, light from engines, explosions and suns. Sound: a gravity tone, a thump when a pressure wave passes, a rising tone for a sling and for speed, and music in three pieces of three layers each. The picture: star dust that falls toward bodies, a background grid that bends, starlight bent near heavy bodies, speed lines, particles that bounce off walls, and a short slowdown at a huge explosion. A new font and a pass over every menu in Swedish and English, with backdrops behind text over the world. A new mission, Flykten, with a world wave. Decor, building blocks, looks to unlock, the ghost of the best lap. Settings for colour vision, fewer flashes, hold or toggle, the ghost and the grid. A package with its own Java. Since 2026-12-11: the two teams' marks differ in shape, a team's bots share its tasks by personality, and a heap of loose objects at rest stops turning.

## Decided in advance

- **Questions 1–7 decide the check, and nothing else does.** They are the plan's human check for W9 (`docs/genomforandeplan.md`, "W9 Finslipning och paket"), word for word: *"Ljud och känsla. Paketet går på en annan dator. Uppdraget "Flykten" ser ut och känns som tänkt."*
- **The scale.** Where a question asks for a number: **1** must be changed before the game is handed over; **2** poor, should be changed; **3** acceptable; **4** good; **5** as I wished.
- **The check is passed if all three hold:**
  1. **Ljud och känsla.** Each sound of questions 1–4 was heard, on the speakers you play on, and is rated 3 or higher. No sound had a fault: a click, a sound cut off, distortion, or a sound you turned down because you could not stand it. The picture in motion (question 5) is rated 3 or higher, and nothing in it is named "must change before the game is handed over".
  2. **Paketet går på en annan dator.** Question 6 a–d are all yes: on a Mac with Apple silicon and no Java, `Fysix2.app` started after the Gatekeeper step, reached the main menu, played a duel, and was heard.
  3. **Flykten ser ut och känns som tänkt.** You won Flykten within ten minutes of trying, from its briefing alone, without reading part 3's "after your tries" box first (question 7 a). You knew what to do (7 b). The chase, the fairness and the look are each rated 3 or higher (7 c–e).
- **My reading, to change before you start if you want.** "Känsla" is read as the feel of the picture and the sound in motion, not as whether the game is fun overall. Fun was asked in earlier waves. Colour vision, the menus and text, Belägringen and part E do **not** decide the gate. They decide the statuses of their own requirements (section 11). If you want any of them to decide the gate, say so before you start. A rule changed afterwards does not count.
- **The gamepad in the package** (question 6 e) does not decide the gate. FX_R19.08 is set to `klar` only when 6 a–d **and** 6 e are yes, or when you say the pad need not be checked for it. If you have no gamepad at the second Mac, answer "no pad".
- **What a "no" means:**
  - **A sound or a picture rated 1 or 2:** it becomes a value to try (every one is in `assets/data/audio.json`, `assets/data/tuning.json`, or the parameter files under `assets/sounds/` and `assets/music/`), and that item is asked again on a later build.
  - **The package did not start or play:** it becomes a fix, and part 5 is repeated with the new package.
  - **Flykten not won in ten minutes, or rated 1–2:** its timing or texts are changed (one number or one line in `assets/missions/flykten.json`), and part 3 is played again, if possible by someone who has not seen it.
  - **A fault:** it becomes a fix, with a test that shows it.
- **The rest decides nothing** for the gate. Questions R1–R24 and the decisions in section 12 become fixes, values to try, or proposed changes to requirements. They also move statuses: a requirement whose `manuell:` points to `docs/waves/W9/grindrapport.md` becomes `klar` only when you have answered its question and signed. **FX_R13.12 stays `pågår` whatever you answer.** It lacks a test (gate report, part E).
- **No answer stops the build.** The W9 gate is passed only when you have answered questions 1–7 and signed section 17.

## What to note while you play

- **For each part:** a box to fill in stands under it. One word per line is enough.
- **Anything that clicked, stuttered, cut off, droned, flashed or looked wrong:** where, and what you had just done.
- **Your speakers or headphones,** and the volume you played at. The sound judgement belongs to them.

The log goes to `flygningar/spelprov-w9.log`. Every match is saved in `flygningar/` as a recording. A recording plays back only in the build that made it. **The package (part 5) saves no recordings.** The launcher saves them only when `./gradlew run` says where (`desktop/.../DesktopLauncher.java:55`). The package writes its log only if you start it from Terminal (part 5).

**The screen text is in Swedish.** Below, what you see on screen is written `like this`. Distances are in the game's unit e. A fighter is 12 e across.

**Since 2026-12-20 the menus, the display, the radar and the map look new** (the cockpit look, `docs/adr/0123`). Keys and routes are as before. What differs on screen:
- **Titles and row names are in CAPITALS** in the font Audiowide. `Spela` reads `SPELA`, `Spelare 2` reads `SPELARE 2`. A row's value is written as before: `människa`, `bot Bruno, medel`, `jagare, efterbrännare`. Long texts are in Titillium Web, as before.
- **The chosen row is a yellow band** with a dot. A value you can change with Left and Right stands between two small yellow arrows.
- **The help at the bottom is drawn as keys**: `UPP/NED` in a frame, then `välj rad`, and so on.
- **The setup** has a panel `MATCH` (`LÄGE`, `BANA`, `REGLER` …) and a card for each player (`SPELARE 1` with `LIV`, `SKEPP`, `BOMBER`). A seat set to `ingen` is a card of one line. **`STARTA` is a button at the bottom left.** Down still goes row by row as before; past the last card it reaches `STARTA`. Up once from `LÄGE` also reaches it. A picture of the level, or of the ship while a `SKEPP` row is chosen, stands under the cards.
- **The settings**, in the 1280 × 720 window at 100 % text, are in six panels: `LJUD`, `BILD`, `KAMERA`, `LÄSBARHET OCH SPRÅK`, `SPEL`, `STYRNING`. All 28 rows show at once. `TILLBAKA` is a button at the bottom left. Down still goes in the old order, so it jumps between panels. **At 150 % and 200 %, and in 1024 × 640 at any size, the settings are one scrolled list**, as before. So is the setup in 1024 × 640. In a list, `STARTA` and `TILLBAKA` are the last rows, not buttons.
- **The display** in a match is a panel per player: the name and `FART` at the top, two dials (hull and shield, energy and fuel), the weapon and the equipment beside them, then the other lines as text.
- **The radar** is a round screen with a turning sweep. **The map** (hold N, or Tab for player 2) has a frame and a legend at the bottom.
- **The results, the tournament and the ranking** are tables in columns.

| On screen | Means |
|---|---|
| `Spela`, `Turnering`, `Flyglabb`, `Editor`, `Inställningar`, `Profiler`, `Eftertexter`, `Avsluta` | the main menu's eight rows. `Eftertexter` (credits) is new, seventh |
| `Läge`: `Duell`, `Lopp`, `Lopp, först i mål`, `Vågor`, `Uppdrag`, `Strid` … | the modes. From `Duell`, Right once is `Lopp`, four times `Uppdrag` |
| `Uppdrag` (the row under `Läge`) | which mission: starts at `Övningen` |
| `Spelare 2`: `människa`, `bot …, medel` | who flies the seat |
| `Ljud: allt`, `Ljud: effekter`, `Ljud: musik`, `Ljud: gränssnitt` | the four volumes, in the panel `LJUD` at the top left of `Inställningar` |
| `Textstorlek`, `Färgseende`, `Färre blixtar`, `Gas`, `Förmåga`, `Skugga i lopp`, `Bakgrundsnät` | settings rows 15–21 by Down. On screen the first three are in the panel `LÄSBARHET OCH SPRÅK`, the last four in `SPEL`. `Färgseende` is `normalt`, `rött-grönt` or `blått-gult`; `Gas` and `Förmåga` are `håll` or `växla`; the rest `på` or `av` |
| `Språk`: `svenska` | the language, last in the panel `LÄSBARHET OCH SPRÅK`. Up once from `TILLBAKA` (the button at the bottom left; in a list, the last row) reaches it |
| `Upp/ned: välj rad  ·  Enter: välj` | the help at the bottom, drawn as keys in frames: `UPP/NED` välj rad, `ENTER` välj |
| `(3 rader nedanför)`, `(2 rader ovanför)` | in the small window or at a larger text size, more lines below or above; Down or Up reads on |
| `Paus`: `Fortsätt`, `Börja om uppdraget`, `Avbryt matchen` | pause in a mission |
| `Tom tank, tillbaka till start` | a ship brought back after running dry, in a team match (new since W8) |

## 1. Start (5 min)

1. Make sure the screen is awake, and the sound is on at the level you normally play at.
2. In the folder `fysix2`, run:

   ```
   mkdir -p flygningar && ./gradlew run 2>&1 | tee -a flygningar/spelprov-w9.log
   ```

3. The window opens at 1280 × 720. It can be made larger, and no smaller than 1024 × 640.
4. In the menus, Up and Down choose a row, Enter picks it, and Esc goes back. Left and Right change a row's value.
5. **Check the settings once** (`Inställningar`, Down four times from `Spela`). As shipped, `Ljud: allt` is 80 % and `Ljud: musik` 60 %. `Färgseende` should say `normalt`, `Färre blixtar` `av`, and `Bakgrundsnät` `på` (`LJUD` top left; `Färgseende` and `Färre blixtar` in `LÄSBARHET OCH SPRÅK`; `Bakgrundsnät` in `SPEL`). If they do not, someone has played before: note what they say, and set them so for parts 2–4.
6. **Open every mission** (needed for parts 3 and 7). Leave the game (`Avsluta`). In a terminal, in the folder `fysix2`:

   ```
   mkdir -p ~/.fysix2
   [ -f ~/.fysix2/framsteg.json ] && cp ~/.fysix2/framsteg.json ~/.fysix2/framsteg-fore-w9.json
   cp tools/playtest/framsteg-alla-oppna.json ~/.fysix2/framsteg.json
   ```

   Start the game again with the command in step 2. The tester's file holds one win, with one star, of each of the thirteen missions, Flykten among them, for the player without a profile. Keep `Spelare 1` as `människa` in missions. When you are done with everything, put your own file back with the game closed: `mv ~/.fysix2/framsteg-fore-w9.json ~/.fysix2/framsteg.json`, or `rm ~/.fysix2/framsteg.json` if you had none.

## 2. Sound and music (20 min)

**This part decides the check:** questions 1–4. The builders cannot hear. The tests show which sound plays, when, how loud and how high, nothing more (`docs/adr/0101`).

**What each sound is (read in the files):**
- **The gravity tone:** a low hum that grows louder and a little higher as the pull where your ship is grows. It is silent below 10 e/s² and full at 200 e/s². With several players, one tone follows the strongest pull on any living player's ship.
- **The thump:** when the front of a pressure wave passes the camera, a short low thump. For about a second the rest of the sound dips in volume and pitch, then comes back.
- **The sling tone:** a rising tone when your ship gets a sling's bonus.
- **The speed tone:** a hum that rises while your ship is over the soft limit of 450 e/s (rules `Modern`).
- **The music:** three pieces. Each level chooses one. Each piece has three layers that play together:
  - **calm**, always;
  - **tension**, while an enemy ship is within 900 e of yours, and for 4 s after;
  - **battle**, while a shot or an explosion is within 700 e, or your ship is hit, and for 6 s after.

  Each layer fades in and out over 1.5 s.

| Piece | Character (the builder's words) | Where you hear it |
|---|---|---|
| `drift` | A minor, 76 beats a minute, slow and open | every mission but Flykten and Belägringen |
| `orbit` | D minor, 100 a minute, the standard | the duels, the races, Vågor |
| `pursuit` | E minor, 132 a minute, fast | the six team levels (the sixth is W9b's `Moderskeppen`), Belägringen, Flykten |

### A. A duel against a bot: Orbit, the gravity tone, the thump (10 min)

`Spela` (Enter). `Läge` stays `Duell`, `Bana` `Tvillingarna` (the first). On `SPELARE 2` (the top row of the second card) press Right until it reads `bot …, medel`. Then `STARTA`, the button at the bottom left: Down past the last card, or Up once from `LÄGE`.

*W9b:* stop at `medel`. One more step is `svår`, which in this build slings round the planets and bends its shots (`0119`). It is W9b's to judge, not this part's.

1. **The gravity tone.** Fly slowly down toward one of the two planets until you nearly touch it, then away into open space. Then hover close to the small moon. Does the hum come and grow as you near a planet? Does it tell you anything? Is it felt, or does it drone?
2. **The music.** At first, far from the bot, you should hear calm alone. Fly toward the bot: tension comes in within 900 e. Fire at it: battle comes in. Then fly far away and wait about ten seconds: the layers should go out again. Do they sound calm, tense and like battle? Do they sit together as they come in?
3. **The thump.** Destroy the bot, or let it destroy you, close by. Bombs give explosions too. Is a thump heard as the ring passes you? Does the rest of the sound dipping feel like a wave passing, or like a fault?
4. **The sling tone.** Dive past a planet close and fast with the engine on. If the sling counts, you hear a rising tone and see short white lines stream past the ship. Try three or four times.

```
Speakers / headphones: …   volume: …
Gravity tone: heard (yes / no)   grows with the pull (yes / no)   1-5: …   drones? …
Orbit: 1-5 …   calm / tension / battle recognised: … / … / …   layers together: …   came in at the right moment: …
Thump: heard (yes / no)   1-5 …   dip felt like (a wave / a fault / not noticed)
Sling tone: heard (yes / no)   1-5 …   welcome or tiring: …
```

### B. A mission without enemies: Drift (3 min)

`Spela`, `Läge` Right four times: `Uppdrag`. The row `Uppdrag` says `Övningen`. `Starta`, read the briefing, Enter. Fly for two or three minutes. With no enemy, you should hear only the calm layer. Leave with Esc, `Avbryt matchen`.

```
Drift: 1-5 …   would you keep it on for a long mission? …
```

### C. Pursuit (in parts 3 and 7)

You hear Pursuit in Flykten (part 3), with no enemies, so the calm layer only. You hear all of its layers in Belägringen (part 7). If you skip part 7, play one Strid on Dubbelstjärnan against bots for two minutes: `Läge` Right five times from `Duell`, `Skepp 4`, with `Spelare 2` to `4` as `ingen`. `Bana` stays `Dubbelstjärnan`, the first (*W9b:* not `Moderskeppen`, the last, where you would go aboard a mother ship). Answer for Pursuit after those.

```
Pursuit: 1-5 …   battle layer like battle: …
```

## 3. Flykten (15 min)

**This part decides the check:** question 7.

**Before your first try, read only this.** `Spela`, `Läge` `Uppdrag`, then on the row `Uppdrag` press Right **eight** times from `Övningen`: `Flykten`. `Starta`. Read the briefing as a player would, then Enter. Play. After a loss, `Försök igen` in the results, or Esc and `Börja om uppdraget`, starts again. **Note the time you start and each try's end** (won, or how it was lost) until your first win, or until ten minutes have passed.

```
Started at: …   tries until the first win: …   minutes: …   (or: not won in ten minutes)
Each try, one word (won / star / wave / edge): …
Stars of the first win: …
```

**After your tries, read this box.**

> **What the files say.** Novan explodes 6.5 s after the start. Its wave goes out through the whole level, and it destroys a ship it catches before the system's edge, 3 500 e east of the star. The way round outside the star's pull is too long; the way out is a dive past the star's north flank with the engine on. The engine gives more speed close to a body, and the star gives a sling bonus. The warning `Starta nu! Tätt norr om Novan, sedan österut!` comes at 2 s and is typed whole by 3.1 s. When the star explodes, the camera goes to it for 1.5 s, then back to your ship. A huge explosion slows the game for a moment (to 0.35, back to full over 0.6 s); with one person at the screen it should happen here (its push is 20 000, against the 7 350 needed: read, not seen).
>
> **What the probes measured** (the builder's flights, not a person's): a run with the throttle held and the nose at a point just north of the star wins if it starts by about 3.3 s. A run started at 1.5 s, after reading the start text, wins aimed 500–1 200 e from the star's centre (250–950 e above its surface). 51 of 72 held flights won. Two stars rather than three come from grazing the star's heat.

Now fly it **three more times**, trying different things: start late (after the warning), pass wide, pass close. Then answer:

- **Understanding.** Did the briefing and the start text tell you what to do? Was `Starta nu!` read in time? Was the short warning clear without "Full gas"?
- **The chase.** Did you see the wave coming behind you? Did it feel like being chased? Did the 1.5 s cut to the star read as "the star exploded, the wave is coming"? Was the jump back to your ship clear, or jarring? In a fast run your ship is off the picture during the cut: did that make you feel less in control?
- **A late win.** A ship that wins late is thrown on by the wave after the end, unhurt. Did that look like an escape?
- **Fairness.** Is it fair that the wave destroys a ship it catches inside the edge? Fair for a first try, or right for the end of a branch?
- **The look.** Did the explosion and the wave sweeping the whole level look as meant? Was the star's heat near the pass clear enough to avoid?
- **The slowdown** (FX_R14.18). Did the moment of slowdown at the explosion feel like weight, or like the game stuttering? Did you notice it at all, among the cut, the thump and the flash?

```
Understood from briefing and texts: (yes / partly / no)   warning read in time: …
Chase seen: …   felt chased 1-5: …   cut to the star: (helps / jars / not noticed)
Late win looked like an escape: …   fair 1-5: …   looks as meant 1-5: …   heat clear: …
Slowdown: (weight / stutter / not noticed)
```

## 4. The picture in motion (15 min)

**This part decides the check:** question 5. Answer the R questions on the way (section 10).

1. **The glow, light and dust: a duel on Tvillingarna** (as in part 2 A). Fly round for three minutes. Does the glow pulse or smear as things move? Does an engine's light, or an explosion's, read as light? Does the star dust (faint grains, drawn as short streaks when they move) read as dust falling toward the planets, or as noise? Can the dust be told from the speed lines? Does any of it tire the eye?
2. **The grid** (FX_R14.10). The faint blue square grid behind the field bends toward the bodies and ripples as a wave passes. Does it make gravity seen? Is it too busy, or too faint? Then set `Bakgrundsnät` to `av` in `Inställningar`, play a minute, and set it back to `på`. Which do you prefer?
3. **Bent starlight** (FX_R14.11). `Bana` Right twice from `Tvillingarna`: `Månringen`, whose middle body is large. Fly past it and watch the stars behind its edge. They are pushed out from it, as through a lens. Do you notice it at all? Does it read as light bent by gravity, or as a fault in the picture?
4. **Particles at walls.** `Bana` `Grottan` (Right once from `Tvillingarna`). Fire at a wall and thrust along one. Do the sparks and exhaust bounce naturally? Do they swirl aside as a ship passes through them?
5. **Players told apart** (FX_R14.19, style B's named risk). With a bot or a second person at play zoom, under the glow: can you tell the ships apart by colour and by the mark (none, a dot, a bar across, a tail behind)? Can you tell a planet from a wall by shape alone? In style B they share one colour. In a match of two teams each ship also has its team's mark: a **red circle** or a **blue square**, standing clear outside the player's ring (new since 2026-12-11; you see it in 8 E, or in the Strid of 2 C). Can you tell the two teams apart by that shape as well as by colour?
6. **Things that turn.** Since W9 every loose object that is not anchored turns by the friction of its contacts. Asteroids are drawn turned; cargo, mines, the ball, flags and crystals turn but are not drawn turned. If you play Budet or Boll later, does a cargo or the ball that rolls look and play right? Since 2026-12-11 an object that touches something and has nearly stopped moving (under 1 e/s, averaged over half a second) also stops turning, so a heap of stones at rest should lie still. **No shipped level has a heap**, and the flight lab's `1` and the editor's `A` make round objects, which do not show a turn. If you want to judge it, ask the builder before the sitting for a level with a heap of asteroids. It goes in `~/.fysix2/banor/` and shows in the setup's `Bana` row as `… (egen)`. Does the heap, once settled, look at rest? Does a stone that is struck start turning naturally? Otherwise answer "not tested".
7. **Smoothness.** Did anything stutter or jerk?

```
Glow and light 1-5: …   dust 1-5: …   tiring: …
Grid: shows gravity (yes / no)   busy / right / faint   on or off: …
Bent stars: (noticed / not noticed)   reads as (bending / a fault)
Sparks at walls: …   told apart by colour and mark: …   planet from wall by shape: …
Heap at rest looks at rest: (yes / no / not tested)
Stutter: …   must change before the game is handed over: …
```

## 5. The package on another Mac (20 min)

**This part decides the check:** question 6. `./gradlew :desktop:packageCheck` already starts the package on the builder's Mac from an empty folder and fails unless the menu comes within 5 s (`docs/adr/0102`). A computer that already has Java cannot show that a player needs none. *After the merge:* the builder ran it on the merged build, `main` at `76fffde8`, on 2026-12-19: passed, the main menu drawn 2.95 s after the start, nothing logged as a warning or an error (`grindrapport.md`, addendum of 2026-12-19).

**The builder prepares it** (ask for it before the sitting): `./gradlew :desktop:appImage` in the folder `fysix2`, on the commit of `main` you play, then `ditto -c -k --keepParent desktop/build/package/image/Fysix2.app Fysix2.zip`. Built from `76fffde8` on 2026-12-19, the program is 65 MB and the zip 46.8 MB; that zip lies beside the folder `fysix2`, as `Fysix2.zip`. It is for Apple silicon only; it does not run on an Intel Mac. It is not signed by a developer account.

**On the second Mac:**
1. **Check that it has no Java.** In Terminal: `/usr/libexec/java_home -V`. It should say it cannot find any Java (macOS words this in its own way). If a Java is listed, the Mac does not show the point: use another, or note it.
2. **Move the zip there** by AirDrop, a USB stick or a download, and double-click it to unpack. Move `Fysix2.app` to `Program` (Applications) or leave it where it is.
3. **Open it.** A Mac that got it by AirDrop or a download will refuse it at first ("Apple could not verify 'Fysix 2' is free of malware"). Then once: System Settings, Privacy & Security, "Open Anyway" for Fysix 2, and confirm. Or in Terminal: `xattr -dr com.apple.quarantine Fysix2.app`. Note which you did, and whether the steps were clear.
4. **Does the main menu come?** Note roughly how many seconds after the double-click.
5. **Play a duel** against a bot on `Tvillingarna`, two minutes, with the sound on. Is the sound heard, music and effects?
6. **A gamepad, if you have one.** Plug it in before the game starts. As shipped, player 3 has the first gamepad (`Inställningar`, `Styrning, spelare 3`, `Enhet`). In a duel's setup, set `Spelare 3` to `människa` and play a minute on the pad. Do the stick, thrust (RT) and fire (A) work? Whether the pad's native library works from the package has not been shown (`0102`, addendum).
7. **If something fails,** start it from Terminal to see its log: `Fysix2.app/Contents/MacOS/Fysix2 2>&1 | tee ~/fysix2-paket.log`, and send the file.

```
Second Mac (model, macOS version): …   Java found before: (none / …)
a started after the Gatekeeper step: (yes / no)   which step: …   steps clear: …
b main menu came: (yes / no)   after about … s
c a duel played: (yes / no)
d sound heard: (yes / no)   music: …   effects: …
e gamepad: (yes / no / no pad)   which pad: …
```

## 6. Menus and text (15 min)

Informs R4–R9. Sample sheets of Titillium Web are `docs/waves/W9/font-samples/fonts-plain.png` and `fonts-glow.png`. Audiowide's sample is number 5 in `docs/waves/W9/utseende-2/typsnitt.png`.

1. **The glow** (FX_R16.16). Walk the main menu, `Spela`'s setup, `Inställningar`, `Profiler` and `Eftertexter`. Then a duel's display and its pause (Esc). The two fonts are asked in part 6 B, step 8. Does the halo round the text tire the eye?
2. **Backdrops** (FX_R16.20). In a duel near a sun-bright explosion, and in the pause and the results over the world: does the text stay readable over bright things? Is the panel's edge welcome, or too hard? A display's panel fades while a ship is under it. Did that bother you?
3. **The editor's panel** (FX_R16.16). Main menu, `Editor` (Down three times). Its panel is in B's colours but keeps VisUI's grey shapes, and is not drawn through the glow. The menus now have rounded panels and capitals in Audiowide; the editor has neither. Does it belong with the rest? Leave with Esc.
4. **Swedish and English** (FX_R16.18). Read the help at the bottom, drawn as keys (`UPP/NED` välj rad, `ENTER` välj). Then in `Inställningar` set `Språk` to English and walk the same screens. The levels have English names (Tvillingarna is "The Twins", Novan "The Nova", rules `Modern` and "Classic"). The missions' names and briefings stay Swedish in both languages. Do the texts read well and consistently in both? In English the settings' group `PLAY` has the same name as the main menu's `PLAY`: clear enough? Set the language back.
5. **A small window at 200 %** (FX_R16.15, FX_R16.18). Drag the window to its smallest, 1024 × 640. In `Inställningar` set `Textstorlek` to 200 % (Right four times from 100 %). Open `Spela` and step `Läge` to `Strid`. The rows scroll, with `(… rader nedanför)`. Down on the last row reads on a line at a time to the level's description. Read a mission's results the same way: the results' table is split into two or three tables. Each part has its heading in blue over a line. While you read on with Down, the heading stays at the top. Is reading on that way usable? Set `Textstorlek` back to 100 %. At 100 % in the small window, the team modes' setup shows the level's description **beside** the rows. Does it read well? The settings have 28 rows. In this window they scroll by one even at 100 %: acceptable? (The settings stand in six panels only in the large window, 1280 × 720, at 100 %.)
6. **The credits** (FX_R16.13). `Eftertexter` names libGDX, gdx-freetype, gdx-controllers, VisUI, LWJGL, Jackson, both fonts (Audiowide and Titillium Web) and their OFL, and FreeType's acknowledgement. Read them (Down reads on). Decision 12.8 asks whether they are complete.

```
Font reads well (standard / largest): … / …   sharp: …   halo tires: …
Backdrops: readable over bright: …   edge (welcome / too hard)   fading under a ship: …
Editor's panel belongs: …
Swedish 1-5: …   English 1-5: …   English level names: …   help lines: …
200 % in 1024 × 640 usable: …   description beside the rows: …   settings scrolling by one: …
```

*In part 6.4 and 6.5 (English, small window, 200 %), look at the new look too:* the menus as one list in the small window, the map's legend in English (`MAP Body Wall Goal You`), and a results table read on with Down, its heading staying at the top. No picture shows these (round 3 N5, round 4 N3, round 5 N15, round 6 N21, round 7 N27).

## 6 B. The new look (20 min)

Informs R18–R24. It decides nothing for the gate, as part 6, unless you say before you start that it should. Its answers count toward FX_R16.16, FX_R16.17, FX_R16.18 and FX_R16.20, which `docs/waves/W9/grindrapport.md` signs, and inform FX_R16.04, FX_R16.01, FX_R08.14 and FX_R16.08. FX_R16.04 has no `manuell:` line, so an answer does not move it by itself (as N4 in section 15). The notes in brackets (N1 …) are the image reviews' points left to a person, `docs/waves/W9/bilder-runda-3.md` to `-8.md`.

On 2026-12-20 you wrote that "alla menyer är inte genomtänkta, det är inte snygga och Heads Up display (HUD), mini-map osv. är inte snygga", and answered "B Cockpit" (`docs/adr/0123`; the sketches are `docs/waves/W9/utseende-2/full/cockpit-*.png`). This part asks whether what was built answers that.

1. **The menus** (3 min). Go through the main menu, `SPELA`, `INSTÄLLNINGAR`, `PROFILER`, `EFTERTEXTER` and a pause (Esc in a match).
   - Do the menus look thought through and good? Do they answer "Bara en textlista", "För mycket på en skärm" and "Svårt att se vad som är valt"?
   - Is the chosen row easy to see as you move up and down? Watch it in `SPELARE 2`'s card, which is yellow too, and with the `STARTA` button, which has a yellow frame (round 3, N1).
   - Did you find `STARTA` at the bottom left, and get to it naturally (round 3, N3)?
   - In a team mode's setup, `SKEPP` means the number of ships in `MATCH` and the ship on each card. Clear (round 3, N4)?
2. **The picture in the setup** (3 min). In `SPELA`, step `BANA` through a few levels. Go down to `SKEPP` on a card and step through the classes. Set `SPELARE 2` to `människa` and choose its `SKEPP`. Then `LÄGE` to `Strid`.
   - Does the picture help you choose a level? A ship?
   - It stands in the middle, under player 1's and 3's cards. Better there, or at the right (N22)?
   - In a team mode it shows no bases, ball or zones (N23). Should it?
   - The ship fills the picture as one thin line, whatever its size (N24). Larger, smaller, or right?
   - The small dots are the start points. Did you read them so (N25)?
3. **The display in play** (6 min). A duel on `Tvillingarna` against `bot …, medel` for two minutes. Then the same with `SPELARE 3` and `SPELARE 4` as bots too, for four smaller panels. Since your answer "Ikonerna med den smalare panelen och listen under" (`docs/adr/0130`; the sketches are `docs/waves/W9/utseende-3/`), each panel holds the name, the lives as small ships, the speed and the two dials, and a strip of marks stands under it.
   - Can you read the dials in play without looking away for long: hull and shield, energy and fuel? Get hit until a ring runs red: did you notice which?
   - The numbers nearly touch the inner ring, more in the smaller panels (N9). Is a number ever misread?
   - The strip: a gun's mark and `KANON`; two chevrons and `REDO` for the afterburner; a bomb's mark and a dot per bomb; a weight's mark with the mass and an arrow's mark with the acceleration. Did you understand each mark without being told? Which not?
   - The mass and the acceleration stand as numbers after a mark, with no words. Is that enough for you to see why the ship feels heavier (FX_R03.05)? Yes or no.
   - The lives as small ships after the name. Fine?
   - The goal, `SISTA SKEPP KVAR`, stands once in a box headed `MÅL` at the top in the middle. Fine?
   - With four panels, are they still readable? Did the camera keep every ship in view (N6)? With four players in one view, in a window of 1024 × 640 at 200 % text, the goal box lies over a panel (a limit, `0130`).
   - When a ship, a shot or a crystal passes behind a panel, a chip or the goal box, its ground fades (N5; for the goal box, your answer "Tonas ned som radarn"). Pleasant, or restless?
   - *If you play a team mode:* the score `RÖDA … - BLÅ …` and the time stand once in the goal box. Fine?
4. **A mission's goal box** (2 min). `Övningen` (part 2 B), or Flykten after part 3. The step's text is typed out in the goal box at the top, and the box grows as it types. Each goal has a drawn mark: a box, a ring for one that may be left, a tick when done, a red cross when failed.
   - Is a box that grows while you fly restless?
   - Do the marks read at a glance?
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
8. **The two fonts** (1 min, in place of 6.1's font question). Audiowide is in the titles, the rows and the display's names and numbers. Titillium Web is in the long texts and the help's words. Audiowide's sample is number 5 in `docs/waves/W9/utseende-2/typsnitt.png`.
   - Does Audiowide read well at the standard size? Is it sharp at every size you see, the small dial names included?
   - Do the two fonts sit well together?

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

## 7. Belägringen's moon (12 min, optional)

`Spela`, `Uppdrag`, on the row `Uppdrag` press Left once from `Övningen`: `Belägringen`. `Starta`, read the briefing, Enter.

**What changed (from the files).** The small moon Klippan stands south of Härskaren's path, on its starboard side. Its role is a shelter. A turret does not fire through a body. The briefing says: land due south or south-east of it, and you are hidden from the turrets though they are close. A test shows that a ship landed there is within the starboard turrets' reach for 51 s as Härskaren passes and is never hit, against 439 damage at the same spot without the moon. The path is straight, not bent round the moon as your option named: every bend tried cost the scripted pilot its third star or its margin.

Play it once to a win or a loss. Once, land in the moon's lee while Härskaren passes. Listen to Pursuit's layers.

- Do you see Klippan as a place to hide, and use it? Is a shelter on the starboard side any use while the goals ask for the port turret and the engine astern?
- Would the path bending round the moon play better?
- How does the moon look beside the mother ship?

```
Won: …   stars: …   hid behind Klippan: (yes / tried / no)   useful: …
Bend instead: (yes / no / cannot say)   the moon's look: …
```

## 8. Decor, looks, the ghost, panes joining, and Håll zonen with bots (35 min, optional)

### A. Decor in the editor (10 min)

**No shipped level has decor** (read in the level files). You see it only in a level you draw on. The probe pictures `game-decor.png` and `editor-decor.png` (after `./gradlew :client-gdx:renderProbe`, in `client-gdx/build/render/`) show a test level's.

1. `Editor`. Choose Tvillingarna's line in the list of files and click `Öppna`.
2. Press **8** (`dekor bakom`) and click four or five points around a planet, then Enter: an open line behind the field. Press **9** (`dekor framför`), draw a line across the middle, and click its first point to close it.
3. Choose each (V, click its line). In its panel, try `Parallax`, the colour (`vit`, `fast blå`) and the strength (at most 0.4).
4. **F5** (`Provspela`) and fly through the level.
5. Leave without saving: Ctrl+N twice. **Do not use `Spara`** on a shipped level.

*W9b:* the keys above are unchanged. Two tools are new, `.` (`maskhål`) between `dekor framför` and `byggblock`, and `,` (`skepp`) last. They are not part of this. If you press `,` by mistake the canvas shows a ship class instead of the level: press V to get the level back.

- Does the decor read as far behind and near in front as the camera moves?
- Is it ever taken for a wall, a planet or a ship, at play zoom and under the glow?
- Does decor in front hide a ship or a shot too much?
- Are the two tools and the decor's fields easy to use?

### B. Looks (8 min)

Looks are unlocked by a profile's stars and points of aerobatics (`assets/data/looks.json`): fins at 3 stars, the ring explosion at 6, the spine at 12; the white-hot flame at 1 500 points, embers at 6 stars and 3 000 points, the own-colour flame at 6 000.

**A tester's shortcut.** Earning them by play takes hours.
1. Make a profile named `Prov` (`Profiler`, `Ny profil`), then leave the game.
2. With the game closed, in the folder `fysix2`:

   ```
   sed 's/"player" : ""/"player" : "Prov"/' tools/playtest/framsteg-alla-oppna.json > ~/.fysix2/framsteg.json
   sed -i '' 's/"stuntPoints" : [0-9]*/"stuntPoints" : 6000/' ~/.fysix2/profiler.json
   ```

   This gives `Prov` 13 stars and 6 000 points. It also takes the open missions from the player without a profile, so do it after parts 3 and 7. I have not run these lines.
3. Start the game. On `Prov`'s page, the rows `Skeppsform`, `Motorflamma` and `Explosion` step through the looks. Choose fins, the own-colour flame and embers. Play a duel as `Prov` against a bot, and get destroyed once.

- Are the fins, the spine, the white-hot and own-colour flames, and the ring and embers explosions worth unlocking?
- Are the players still told apart by colour and mark when they wear them?
- Are the thresholds fair: 3, 6 and 12 stars; 1 500, 3 000 and 6 000 points?
- *To note:* the profile's line `Flygkonst … poäng` before and after a duel in which you sling round a planet a few times. Did it grow? (No test shows this link. FX_R13.12 stays `pågår` whatever you answer.)

### C. The ghost of the best lap (5 min)

`Spela`, `Läge` Right once: `Lopp`. `Bana` `Runt planeten`. Set `Spelare 1` to your profile. Race once to the finish, then again. `Skugga i lopp` is `på` as shipped: your best lap is drawn as a faint outline in your colour.
- Is the ghost (at 0.3 of the colour) ever taken for a ship?

### D. Panes joining, with a second person (5 min)

A duel of two people on `Månringen`. Fly far apart until the screen splits, then come together until it joins (below 0.8 of the widest view; `camera.joinShare`).
- Is the cut between one pane and two too abrupt?

### E. Håll zonen, alone with bots (10 min)

**Why.** When one person plays Håll zonen with bots, the person's side wins about three matches in four among bots on Fyrklövern (`docs/adr/0109`, `0110`). The cause is the order in which the named bots are dealt to the teams, not your seat. You chose to keep it and let the playtest ask whether it feels wrong (`0110`). Since 2026-12-11 a team's least cautious bot holds the zone and the others contest; on a level with one zone, such as Fyrklövern, that does not change the lean.

`Spela`, `Läge` Right nine times from `Duell`: `Håll zonen`. `Bana` Right twice from `Månkarusellen`: `Fyrklövern`. Keep `Mål` `först till 60 poäng`, `Tid` `3 min`, `Skepp` `4` and `Lag` `två lag`. On `Spelare 2` press Right until it reads `ingen`. You fly with one bot against two. The three bots fly at `medel`, as in the measurements above; W9b changed only `svår`, which no row here chooses. Play two or three matches. The score line reads `Röda … - Blå …`; you are on the red team.

- Does your side seem to win too easily, or the other side's bots seem weak? Does a win feel earned?
- Can you tell your team from the other by the marks alone: red circles round yours, blue squares round theirs (4.5)?
- *If you have time:* one `Samlarkamp` on `Månkarusellen` (`Läge` Left twice from `Håll zonen`), seated the same way. Your bot teammate may leave its crystals to chase a carrier of the other team. Help, or desertion? (`0109`)

```
Decor: depth reads: …   taken for something solid: …   hides a ship: …   tools easy: …
Looks worth unlocking: …   still told apart: …   thresholds: …   Flygkonst grew: (yes / no / not tried)
Ghost taken for a ship: …   join/split cut: (fine / abrupt)
Håll zonen: matches won … of …   too easy: (yes / no / cannot say)   teams told apart by circle and square: …
Samlarkamp teammate chasing: (help / desertion / not tried)
```

## 9. Colour vision and fewer flashes (10 min, optional)

**A. Colour vision** (FX_R16.10). Only a person with impaired colour vision can answer this. If none is at hand, answer "not tested". FX_R16.10 then stays `pågår`. In `Inställningar`, set `Färgseende` to `rött-grönt` (for red-green weakness) or `blått-gult` (for blue-yellow). Play a Strid of four ships against bots on `Dubbelstjärnan` for two minutes, and look at the radar too.
- Can the player tell the four players and the computer's red apart, in play and on the radar? And the two teams, now also by shape: a circle for red, a square for blue (4.5)?
- On the round radar, can you find each player? In the display, can you see when a dial runs red, and which one?

**B. Fewer flashes** (FX_R16.10). Set `Färre blixtar` to `på`. Then the picture does not shake, the flash of an explosion and its light are 0.3 as bright, a protected ship does not blink, the grid's ripple is calmer, and there is no slowdown. Play a duel with many explosions, and fly Flykten once.
- Does anything in play still flash in a way that would trouble a player sensitive to it?
- The radar's sweep still turns. Should it stop under `Färre blixtar`?

Set both back afterwards.

```
Colour vision: kind: …   setting: …   four players and red told apart (play / radar): … / …   (or: not tested)
Fewer flashes: still flashing: …
```

## 10. Questions

**The check.** Answer these first. Questions 1–7 decide it.

1. **The gravity tone** (FX_R15.04). Heard near a planet, on your speakers, and growing with the pull? (yes / no) 1–5. Felt, or drones?
2. **A passing wave** (FX_R15.05). Thump heard? (yes / no) 1–5. The dip of the rest: like a wave passing, or like a fault?
3. **The music** (FX_R15.06). Drift, Orbit, Pursuit: 1–5 each. Do calm, tension and battle sound so, and sit together? Do they come in at the right moments (900 e, 700 e)?
4. **Sling and speed** (FX_R14.15). The rising tone: welcome or tiring, 1–5. The speed lines: seen, and read as speed, 1–5.
5. **The picture in motion.** The glow, light, dust, grid and particles together, 1–5. Anything tiring? Anything that must change before the game is handed over?
6. **The package** (FX_R19.08). a started without Java after the Gatekeeper step; b reached the main menu; c played a duel; d sound heard; e a gamepad worked (yes / no / no pad).
7. **Flykten.** a tries and minutes to the first win (or "not in ten minutes"); b understood from briefing and texts (yes / partly / no); c felt chased, 1–5; d fair, 1–5; e looks as meant, 1–5.
8. **Open question.** What one thing about the sound or the look would you change first?

**The requirements.** These move statuses, not the gate.

- **R1 FX_R14.10 the grid** (4.2). Makes gravity seen? Busy, right or faint?
- **R2 FX_R14.19 told apart** (4.5, 8 A, 8 B, 8 E). Players and teams by colour and shape at play zoom, the teams by a red circle and a blue square; a planet from a wall by shape; decor never taken for something solid.
- **R3 FX_R16.10** (9). Colour vision told apart; fewer flashes enough.
- **R4 FX_R16.16** (6.1, 6.3). Menus, displays, results and radar read well through the glow? The editor's panel belongs? (The new look: see part 6 B and R18–R24.)
- **R5 FX_R16.17** (6.5, 6 B.8). Both fonts: Audiowide in titles, rows and the display; Titillium Web in long texts. Do they read well at the largest size, and are they sharp at every size on your screen? The standard size and the two together are R24.
- **R6 FX_R16.18** (6.4, 6.5). Swedish and English read well and consistently; English level names; reading on with Down usable; the description beside the rows.
- **R7 FX_R16.20** (6.2). Text over the world readable; the panel's edge.
- **R8 FX_R16.15** (6.5). 200 % usable in a small window.
- **R9 FX_R16.13** (6.6). See decision 12.8.
- **R10 FX_R14.18** (3). The slowdown: weight or stutter.
- **R11 FX_R14.11** (4.3). Bent starlight noticed; bending or fault.
- **R12 Things that turn** (4.6). A rolling ball or cargo looks and plays right; a heap at rest looks at rest (or "not tested").
- **R13 Belägringen** (7). Klippan seen and used; the bend; the moon's look.
- **R14 Decor** (8 A). Depth; never solid; hides too much; tools easy.
- **R15 FX_R13.12 looks** (8 B). Worth unlocking; told apart; thresholds. Stays `pågår`.
- **R16 The ghost and the panes** (8 C, 8 D). Ghost never taken for a ship; the join/split cut.
- **R17 Håll zonen alone with bots** (8 E, `0110`). Does your side's lean among bots feel wrong? Samlarkamp's chasing teammate: help or desertion?
- **R18 FX_R16.16, FX_R16.04 the menus** (6 B.1). Thought through and good, 1–5. Do they answer your three complaints? The chosen row, `STARTA`, `SKEPP` twice.
- **R19 FX_R16.04 the setup's picture** (6 B.2). Does it help, 1–5? Where, what it shows, the ship's size.
- **R20 FX_R16.16, FX_R16.01, FX_R03.05 the display** (6 B.3–4). The dials and the strip read in play, 1–5. A red ring noticed; the numbers by the ring; which marks were not understood; the mass and the acceleration as marks enough (yes / no); four panels; the goal box, and a mission's growing.
- **R21 FX_R16.16, FX_R08.14 the radar** (6 B.5). 1–5. Own ship found; like the sketch; the sweep.
- **R22 FX_R16.08 the map's legend** (6 B.6). Enough? Keep clear of the panel?
- **R23 FX_R16.16, FX_R16.20 the tables** (6 B.7). 1–5. The heading; the wide panel.
- **R24 FX_R16.17 the two fonts** (6 B.8). Audiowide reads well and is sharp, standard size and small; the two together. *This replaces R5's "the font".*

## 11. Where each question of the gate report is met

The gate report is `docs/waves/W9/grindrapport.md`.

| Gate report section | The question | Part | Answer under |
|---|---|---|---|
| Ljud och känsla | FX_R15.04 gravity tone | 2 A | 1 |
| | FX_R15.05 a passing wave | 2 A, 3 | 2 |
| | FX_R15.06 the music | 2 A–C, 7 | 3 |
| | FX_R14.15 sound half, visual half | 2 A, 3, 4.1 | 4 |
| Paketet | FX_R19.08 | 5 | 6 |
| Colour vision and fewer flashes | FX_R16.10 colour vision, fewer flashes | 9 | R3 |
| | FX_R14.19 players and teams (circle and square); planet and wall | 4.5, 8 E | R2 |
| The menu and text pass | FX_R16.17 the two fonts | 6 B.8, 6.5 | R24, R5 |
| | FX_R16.16 one look through the glow; the editor's panel | 6.1, 6.3 | R4 |
| | FX_R16.20 backdrops | 6.2 | R7 |
| | FX_R16.18 wording; what does not fit | 6.4, 6.5 | R6 |
| | FX_R16.13 the credits' licences | 6.6 | decision 12.8 |
| | FX_R16.15 text size | 6.5 | R8 |
| The new look (`0123`–`0129`) | FX_R16.16, FX_R16.04 the menus | 6 B.1 | R18 |
| | FX_R16.04 the setup's picture | 6 B.2 | R19 |
| | FX_R16.16, FX_R16.01, FX_R03.05 the display; a mission's goal box | 6 B.3, 6 B.4 | R20 |
| | FX_R16.16, FX_R08.14 the round radar | 6 B.5 | R21 |
| | FX_R16.08 the map's legend | 6 B.6 | R22 |
| | FX_R16.16, FX_R16.20 the tables in columns | 6 B.7 | R23 |
| | FX_R16.17 the two fonts | 6 B.8 | R24 |
| Part C2 | FX_R14.10 the grid | 4.2 | R1 |
| | dust, speed lines, particles | 4.1, 4.4 | 5 |
| | FX_R14.11 bent starlight | 4.3 | R11 |
| | FX_R14.18 how the slowdown feels (its reading is settled, `0107` 4) | 3 | R10 |
| Flykten | time and understanding; the chase; fairness; the look | 3 | 7 |
| | things that turn; a heap at rest | 4.6 | R12 |
| Belägringen's moon | seen and used; the bend; the look | 7 | R13 |
| Part E | decor (FX_R14.19 and play) | 8 A | R14, R2 |
| | FX_R13.12 looks | 8 B | R15 |
| | the ghost; the join | 8 C, 8 D | R16 |
| Open points (`0110`) | the Håll zonen lean, alone with bots | 8 E | R17 |

**Requirements with `manuell: docs/waves/W9/grindrapport.md`** (`docs/krav/krav.yaml`): FX_R13.12, FX_R14.10, FX_R14.15, FX_R14.19, FX_R15.04, FX_R15.05, FX_R15.06, FX_R16.10, FX_R16.16, FX_R16.17, FX_R16.18, FX_R16.20, FX_R19.08. FX_R16.15 and FX_R16.09 are `pågår` without such a line. Answering R6 and R8 informs them but does not by itself move them (section 15, N4).

## 12. Decisions you can give at any time

These are questions the decision notes leave to you, the customer, rather than to the play, and that `0107` did not settle. None stops the build. Answer any by its number.

| No. | The question, in short |
|---|---|
| 12.1 | **One gravity tone for all players** (`0101`): with several players, one tone follows the strongest pull on any living ship, heard from no side. Keep, or one per pane? |
| 12.2 | **What moves the music** (`0101`): only enemies near and fights. Should a race's position or a mission's clock move the layers too? |
| 12.3 | **The builder's reading of style B** (`0099`, `0100`): planets and walls one colour, told apart by shape; profile colours named mint, yellow, rose, indigo; lines 1.6 px; loose rock, slack tethers and slowing zones in faint white; the teams' red, blue and white kept; light from engines, explosions and suns, falling on everything in the world, never on the interface. Accept? |
| 12.4 | **An explosion's flash close up** (`0100`): for a moment it is a disc in the colour of its own light, covering what is under it. Too much? |
| 12.5 | **Fewer flashes as one switch** (`0100`, `0105`): no shake, flash and light at 0.3, no blinking, a calmer grid ripple, no slowdown. Is that FX_R16.10's "möjlighet att minska blixtar", or should each be its own setting? |
| 12.6 | **Hold or toggle for everyone** (`0103`): one setting for all players. Or one per player, when two at one computer need different things? |
| 12.7 | **Missions in English** (`0103`): the missions' names and briefings stay Swedish in both languages. Translate them, and when? |
| 12.8 | **The credits' licences** (`0103`; gate report): the package also carries, by the review's reading (assumed, not checked), OpenAL Soft (LGPL) and GLFW (zlib) through LWJGL, SDL through gdx-controllers, and the Java runtime (GPLv2 with the Classpath Exception). Is the list complete enough? Must those licences ship with the package? |
| 12.9 | **The demo behind the main menu** (FX_R16.13, `0103`): not built. Build it later (which wave), or strike that half? |
| 12.10 | **An unsigned package for Apple silicon only** (`0102`): it needs the Gatekeeper step, and it runs on no Intel Mac. Enough for handing the game over, or should signing and notarising (an Apple developer account) or an Intel package come later? |
| 12.11 | **Windows and Linux** (FX_R18.26, `0102`): not built or run; the CI job has never run, as the repository has no remote. Leave it `pågår` until a Windows or Linux computer or a remote build is at hand? |
| 12.12 | **The stress level ships in the game** (`0102`, 130 KB) so that the frame time can be measured on another computer. Keep, or move to the tests? |
| 12.13 | **Flykten ends the tether branch** (`0104`, N4). Right place? |
| 12.14 | **Rivningen's reactor** now throws the ship at about 40 % of before (top speed 1 265 to 776 e/s), since waves are damped behind walls (`0104`, N5). Accept? |
| 12.15 | **Panes join all at once** (`0106`): three or four players' panes join into one together, not two of them while the others stay apart. Right reading of FX_R08.17? |
| 12.16 | **Guests share one ghost** (`0106`, the builder's choice under `0107` answer 3). Keep? |
| 12.17 | **The W9b plan** (`docs/genomforandeplan.md`, "W9b De åtta Kan-kraven"): its goal, deliveries, proofs and human check are the builder's proposal, which you have not seen (`0107`, answers 8 and 9). Approve, or change? *Since 2026-12-17 the wave is built as the plan proposes, on your answer "ja, bygg W9b" to the builder's proposal to build it so and gather your changes afterwards (`0111`). That answer signed nothing, so this question stands.* |
| 12.18 | **The teams' marks by shape** (`0100`, addendum 2026-12-11, the builder's choice, not asked): a circle for red, a square for blue, 4 px outside the player's ring. Keep, or other shapes? |

**Open from W8, not asked here.** `0107` leaves W8's gate questions 4 (the gamepad's layout, `0095`), 7 (the class values against chapter 3's table) and 9 (the builder's two choices in `0098`) open. So are a sound for a dry return and a dry ship in Håll zonen (`0107`, answer 12). They belong to W8's protocol: `docs/waves/W8/spelprov.md`, decisions 95.1, 80.1 and 93.2, 90.1 and 90.3.

## 13. Earlier waves' checks this sitting could cover

No gate from W2 to W8 is signed. These could be done in the same sitting, each with **its own protocol and its own signature**. Nothing here answers them. Each was written for an older build: W9 added the `Eftertexter` row, moved the settings rows and changed the help lines, and since 2026-12-20 the menus and the display look different (`0123`). So ask the builder to check a protocol against the build before you use it.

- **W2** (`docs/waves/W2/spelprov-protokoll.md`, 5 min): the camera near a planet and in tight passages; whether a sling feels like a win. It fits after part 4. W9's speed lines and sling tone change how a sling feels, so this build is the right one to answer on.
- **W4** (`docs/waves/W4/spelprov.md`, short version 15 min): whether a fight reads under explosions, and whether the game is as playable with every effect at zero. W9 added glow, light, dust and the grid, so the answer on this build is the one that counts. It fits after part 2 A.
- **W6** (`docs/waves/W6/spelprov.md`, core 30 min): whether the bots feel fair; win against the easy one, lose against the hard one. It uses the same duel against a bot as part 2 A. *W9b:* the hard bot of this build is not the one W6's protocol was written for: it also slings round planets and bends its shots (`0119`), so "lose against the hard one" is asked of a more cunning bot.
- **W3** (`docs/waves/W3/spelprov-protokoll.md`): "Hur låter det?" overlaps part 2, but its core is ten matches by two people. It fits only if the second person of part 8 D stays about 20 minutes.
- **W5** (`docs/waves/W5/spelprov.md`, core 20 min): build a playable level in a quarter of an hour. It fits before part 8 A, in the editor.
- **W7 and W8** need a beginner and four people. They do not fit this sitting. When the four people of W8 meet, they could also note Pursuit in the team modes, the panes joining, and whether `Tom tank, tillbaka till start` is understood.

## 14. What only a person can judge

Said once, plainly. I have not started the game. Nothing in this protocol was seen, heard or flown by me. Every fact was read in the files and code at `f37d628`, checked again at `226b2d88` and, after the merge, at `76fffde8` on `main`, or taken from the decision notes, whose figures are the builders' probes. The decision notes say the same of themselves: the builders cannot hear, and flew nothing by hand.

- **How anything sounds:** the tone, the thump, the dip, the music and its layers, on real speakers.
- **How the picture feels in motion:** glow, light, dust, grid, bent stars, speed lines, the slowdown, the cut to the star.
- **Whether a person understands Flykten in time,** and whether it is fair.
- **Whether text reads well,** in either language and at any size, through the glow.
- **Whether the new look is thought through and good:** the menus, the dials, the round radar, the map's legend, the tables and the setup's picture.
- **Whether the teams' marks are told apart at play zoom, whether a heap looks at rest, and whether Håll zonen feels lopsided** when one person plays with bots.
- **Whether people with impaired colour vision can tell the colours apart.** Only such people can say.
- **Whether the package starts on a Mac that has never had Java,** and whether a gamepad works from it.

## 15. For the builder: what was checked, and findings

**Read, at `f37d628`, in the worktree `fysix2-w9`:**
- `docs/genomforandeplan.md` (W1–W9b);
- `docs/waves/W9/grindrapport.md`;
- the decision notes `0099`–`0107` (`0099`, `0101`, `0102`, `0107` whole; the others by their decisions, addenda and sections on what a person must judge), and `0091`'s two addenda of 2026-12-11;
- the protocols `docs/waves/W7/spelprov.md` and `docs/waves/W8/spelprov.md`, and the headings of W2–W6's;
- `docs/krav/krav.yaml` (the W9 requirements with `manuell:`);
- `assets/missions/flykten.json`, `assets/campaigns/stjarnvagen.json`, `tools/playtest/framsteg-alla-oppna.json`;
- the shipped levels' names, modes, music, dust, decor, bodies and sling bonuses (by a script);
- `assets/data/tuning.json` (`explosion.referenceImpulse`, `slowdown.*`, `camera.joinShare`, `ghost.strength`, `speed.softCap`), `assets/data/rules/*.json`;
- `assets/text/sv.json` and `assets/text/names/en.json`;
- in `client-core`: `SettingsEditor` (the rows' order), `GameFlow` (the main menu's rows), `DuelSetup` (the modes and the bot's label), `GameData` (the levels' and rules' order), `GameView.size` and `Slowdown`, `Progress` and `ProfileStore` (file names, profiles by name);
- in `sim`: `Waves` (a world wave gives an `Exploded` event);
- in `desktop`: `DesktopLauncher`, `HomeDirectory`, and `desktop/build.gradle.kts` (the package's name and launcher).

**Checked again, at `226b2d88`, on 2026-12-16:**
- `git log` and `git diff f37d628..226b2d88`: no file under `assets/`, `desktop/` or `tools/` changed, and in `client-gdx` only six team scenes' reference images, so no screen text, row, key or level;
- the diffs of `0d54d50e`, `56dfe1a2` and `ea779614` (`TeamMarks`, `0100`'s addendum of 2026-12-11), of `fdfcf5f7` and `134a7b2d` (`GameMatch`, `0108`, `0109`), of `809543a3` and `f908772e` (`0104`'s two addenda on heaps), `0110`, and `7b49db82` (a test only);
- for 8 E: `DuelSetup` (the modes' order, `Håll zonen` ninth to the right; the team rows and their defaults; the seats' choices), `GameData.LEVELS` (Håll zonen's levels: Månkarusellen, Vågskålen, Fyrklövern), `team.red`, `hud.teamScore`;
- for 4.6: the loose objects of every shipped level and of `assets/stress/level.json`, `assets/data/editor/defaults.json`, `SandboxActions.objectInFront`, and how `SceneBuilder` draws a loose object.

**Not done:**
- The game was not started, no Gradle task was run, and the package was not built.
- No image was looked at; no sound was heard.
- The menu counts ("Right eight times") are worked out from the code's lists, not pressed.
- The two `sed` lines of part 8 B and the `java_home` check of part 5 were not run.
- Part 8 E's counts and defaults, and that a level in `~/.fysix2/banor/` shows as `… (egen)`, are read from the code, not tried. The new marks were not looked at, not even in the references.

**Findings:**

- **N1. The package saves no recordings and shows no log unless started from Terminal.** **Notering.**
  - *What:* `DesktopLauncher.java:55–67` makes `FlightFiles` only when the Gradle task `run` names a folder.
  - *Why it matters:* a fault in part 5 leaves nothing to replay. The protocol asks for a Terminal start if something fails.
- **N2. In Flykten five things happen at once at 6.5 s.** **Notering.**
  - *What:* the camera cut, the thump and the dip, the flash, the slowdown and the board's text all come together (`flykten.json`, event `novan`; `Slowdown`).
  - *Why it matters:* a person cannot judge the slowdown (R10) apart from the rest. Flykten's world wave is the only explosion I found that reaches `slowdown.size`: impulse 20 000 against the 7 350 needed. I did not work out ships', containers' or the mother ship's explosions. If the customer cannot tell, a scene of one huge explosion alone would separate them.
- **N3. Colour vision needs people the customer may not have.** **Notering.** FX_R16.10's colour question can only be answered by players with that impairment. If none is at hand, FX_R16.10 stays `pågår` however the rest is answered.
- **N4. FX_R16.15 and FX_R16.09 are asked in the gate report but have no `manuell:` line.** **Notering.**
  - *What:* the gate report asks "FX_R16.15, text size" in its menu section. In `docs/krav/krav.yaml` both FX_R16.15 and FX_R16.09 are `pågår` without `manuell:`.
  - *Why it matters:* a signature on R6 and R8 does not by itself move either. The builder should say what else each lacks. `0103` names the editor's and the flight lab's text size for FX_R16.15, and the missions in English for FX_R16.09.
- **N5. No shipped level has decor.** **Notering.** Every shipped level's `decor` is empty (script). Part E's decor questions can be answered only on a level the person draws (part 8 A) or from the probe pictures. `0106` says so.
- **N6. No heap can be seen from the menus.** **Notering.**
  - *What:* no shipped level has more than one loose object, and those of `ovningsfaltet` and `skuggsidan` are anchored. The flight lab's `1` (`SandboxActions.java:41–50`, no shape) and the editor's `A` (`assets/data/editor/defaults.json`, `"shape": []`) make round objects, drawn as discs with no turn (`SceneBuilder.java:402–410`). The only shaped asteroids are the stress level's 196 (`assets/stress/level.json`), which no menu offers.
  - *Why it matters:* `0104` (addendum on heaps, "What only a person can judge") asks whether a heap at rest looks at rest. 4.6 can ask it only if the builder gives a level; otherwise R12's heap half stays "not tested".
- **N7. The gate report still names the team's ring, and does not yet carry the Håll zonen lean.** **Notering.**
  - *What:* `docs/waves/W9/grindrapport.md:29` asks for "the team's ring"; since `0d54d50e` the mark is a red circle or a blue square. `0110` ("Decides") says the lean is an open point in the gate report; at `226b2d88` the report has no such point.
  - *Why it matters:* the protocol asks both (R2, R17, and section 11's row "Open points"). The gate report should ask them the same way when it is written.
- **N8. One person cannot measure the lean, only say whether it feels wrong.** **Notering.** The shares are from 40 matches a row, with a standard error of about 8 points (`0109`). Two or three matches in 8 E say nothing about the share. R17 asks only what `0110` leaves to the playtest: whether it feels wrong.

## 16. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W9/spelprov-anteckningar.md`.

```
Date:              Build (commit):              Computer, screen, window size:
Speakers or headphones, and volume:
Second Mac for part 5 (model, macOS):            Gamepad (make):
Reading of "känsla" (as in "Decided in advance", or changed to: …):

1:   heard … grows … 1-5 …
2:   heard … 1-5 … dip: …
3:   Drift … Orbit … Pursuit …   layers: …   moments: …
4:   tone 1-5 …   lines 1-5 …
5:   1-5 …   tiring: …   must change: …
6:   a …  b …  c …  d …  e …
7:   a …  b …  c …  d …  e …
8:
R1:      R2:      R3:      R4:      R5:      R6:
R7:      R8:      R10:     R11:     R12:     R13:
R14:     R15:     R16:     R17:
R18:     R19:     R20:     R21:     R22:     R23:     R24:
Decisions (the number, then the answer; leave out what you do not want to answer):
  12.…
Anything else:
```

## 17. Signature

This is the human check for W9 in `docs/genomforandeplan.md`: *Ljud och känsla. Paketet går på en annan dator. Uppdraget "Flykten" ser ut och känns som tänkt.*

**Not signed.** Nothing in this protocol is approved.

```
Answered and signed by the customer: ______________________________

Date: ______________     Answers given in: (the chat / spelprov-anteckningar.md)
```

Only you sign. The gate report (`docs/waves/W9/grindrapport.md`, "Signatures") has the same line. If you answer in the chat, the builder copies your words into both places, as `docs/adr/0009` says, and tells you where.

## Checked against the merged build, 2026-12-19

**Why.** The protocol was read against the branch `w9`, last at `226b2d88`. On 2026-12-19 the customer had everything merged (`docs/adr/0122`): the folder `fysix2`, on `main` at `76fffde8`, now also holds wave W9b, 63 commits after `w9`'s tip `f6249d33`. This section says what that changed in the protocol.

**How.** By reading and `git` only. I did not run Gradle, start the game, build the package or run a test: the editor's Java extension clashes with the build in this folder (`docs/waves/W9b/grindrapport.md`, "Suites"). Nothing was seen, heard or flown. I started from `git diff w9 main`, found which of the protocol's claims W9b's changes could reach, and read those in the files at `main`. A claim that the diff cannot reach was not read again.

**Read, at `76fffde8`:**
- `git diff --stat w9 main` whole, and `git diff 226b2d88 w9` (two tests and the README only);
- `docs/adr/0122`, `0119`, `0117` (who crews), `0112` (the controls), `0111`; `docs/waves/W9b/grindrapport.md` ("Suites"); the diffs of `README.md`, `docs/krav/krav.yaml` and `docs/genomforandeplan.md`;
- the whole diffs of `assets/text/sv.json`, `assets/text/en.json`, `assets/text/names/en.json`, `assets/data/settings.json`, `assets/data/bots.json`, `assets/data/editor/defaults.json`, `assets/data/ships/scout.json`, the two new rule sets, and every changed line of the thirteen changed levels; `assets/levels/moderskeppen.json`'s head;
- in `client-core`, the whole diffs of `GameData`, `GameFlow`, `DuelSetup`, `SettingsEditor`, `EditorModel`, `EditorSession`, `EditorTexts`, `GameMatch`, `Action`, `InputMapper`, `PadControl`, and the changed lines of `GameScene`, `GameView` (its texts), `SceneBuilder`, `Radar`, `MapView`, `Dust`, `AutoZoom`, `LevelMarks`; `Crews` whole;
- in `ai`, the diffs of `Bots`, `Orders`, `Personalities`, and `DuelBot`'s two gates; in `sim`, the diffs of `Waves`, `Mission`, `Mover`, `Turrets`; in `format`, `FormatVersion` and `JsonCodec`.

**Changed in the protocol** (old → new, and what shows it):

| Where | Old | New | Shown by |
|---|---|---|---|
| "The build this was checked against" | checked at `226b2d88` on `w9` | one paragraph added: checked on 2026-12-19 against `main` at `76fffde8`, play in `fysix2` on `main` | `0122` |
| After it | nothing | a list, "W9b is in this build too": what of W9b shows while W9 is judged | the rows below |
| Part 2, the music table | `pursuit`: "the five team levels" | "the six team levels (the sixth is W9b's `Moderskeppen`)" | `GameData.java:60` (`levels/moderskeppen.json` last in `LEVELS`); `assets/levels/moderskeppen.json` (`"modes" : [ "battle" ]`, `"music" : "pursuit"`) |
| Part 2 A | nothing after "`bot …, medel`" | a note: stop at `medel`; `svår` is W9b's bot | `assets/data/bots.json` (`hard`: `"aim" : "curved"`, `"slings" : true`; `easy` and `medium`: `"slings" : false`, aims unchanged); `DuelBot.java:658–662` and `689–694`; `DuelSetup.java:461–464` (the seat steps `lätt`, `medel`, `svår`) |
| Part 2 C | "`Spelare 2` to `4` as `ingen`." | added: `Bana` stays `Dubbelstjärnan`, not `Moderskeppen` | `GameData.java:44–60` (Strid's levels in order: Dubbelstjärnan, Månkarusellen, Fyrklövern, Moderskeppen); `Crews.java:35–55` |
| Part 5, first paragraph | `packageCheck` "already starts the package on the builder's Mac" | added: last run on W9's code, not on the merged build | `docs/waves/W9b/grindrapport.md:21` |
| Part 5, "The builder prepares it" | "on the commit you play"; "about 67 MB" | "in the folder `fysix2`, on the commit of `main` you play"; "about 67 MB (measured on W9's code, not on the merged build)" | `0122`; nothing under `desktop/` differs between `w9` and `main` |
| Part 8 A, after step 5 | nothing | a note: keys unchanged; new tools `.` and `,`; V brings the level back | `EditorModel.java:93` (`"VREWZYBASGPOKLCIHDX23456789.0UJ1QT,"`), `EditorSession.Tool` (`DECOR_FRONT`, `WORMHOLE`, `BLOCK`, …, `TEST`, `SHIP`); `EditorModel.java:764` (the ship is drawn only while the tool `SHIP` is in hand) |
| Part 8 E | "You fly with one bot against two." | added: the three bots fly at `medel`; W9b changed only `svår` | `DuelSetup.java:273` (`botLevel = filled(1)`), `GameMatch.java:213`; `0119` ("`TeamBalanceTest` plays `medium` bots") |
| Section 12, 12.17 | "which you have not seen … Approve, or change?" | the question kept; added that the wave is built on the answer "ja, bygg W9b", which signed nothing | `0111`; `docs/genomforandeplan.md:342` |
| Section 13, W6 | "the same duel against a bot as part 2 A." | added: the hard bot of this build also slings and bends its shots | `0119`; `assets/data/bots.json` |
| Section 14 | "checked again at `226b2d88`" | "… and, after the merge, at `76fffde8` on `main`" | this section |

No question, no condition of "Decided in advance", no scale and no line of the signature was changed, and no answer was written in.

**Checked and found unchanged:**
- **The main menu:** eight rows, `Inställningar` four Down from `Spela`, `Editor` three. `GameFlow`'s diff touches no menu row.
- **`Inställningar`:** 28 rows; the volumes first; `Textstorlek` to `Bakgrundsnät` rows 15–21; `Språk` just above `Tillbaka` (`SettingsEditor.java:63–102`). W9b's two new rows are on the pages `Styrning, spelare 1`–`4` (`SettingsEditor.java:316–322`), which the protocol does not count.
- **The match setup:** the modes and their order (`GameData.java:63–64`; `DuelSetup`'s diff touches only the classes); every `Bana` count, since `Moderskeppen` is last and has only the mode Strid: the duel's Tvillingarna, Grottan, Månringen; the race's Runt planeten; Håll zonen's Månkarusellen, Vågskålen, Fyrklövern; Samlarkamp's Månkarusellen first; the team rows and their defaults; the seat's choices (`människa`, profiles, `bot …, lätt`, `medel`, `svår`, `ingen`).
- **The missions:** nothing under `assets/missions/` or `assets/campaigns/` differs, so Flykten is eight Right from `Övningen`, Belägringen one Left, and there are thirteen. `tools/playtest/framsteg-alla-oppna.json` is unchanged, and the formats of progress, profiles and settings keep their versions.
- **Every word on screen the protocol quotes:** the two text files only gained lines, but for the editor's help line, which gained `. maskhål` and `, skepp`.
- **Level facts:** the thirteen changed shipped levels differ only in `formatVersion` 9 → 10, `"toughness" : 0.0` on each wall and an empty `wormholes` list. No shipped level has decor, a wormhole, a wall that wears or a heap. The editor's `A` still makes a round object (`defaults.json`, `"shape" : [ ]`).
- **Sound, music, tuning, looks:** `assets/data/audio.json`, `assets/data/tuning.json`, `assets/data/looks.json`, `assets/sounds/` and `assets/music/` do not differ. The other levels' `music` did not change.
- **Flykten and Belägringen:** `flykten.json`, `belagringen.json` (the mission) and their tests do not differ; the levels `novan.json` and `belagringen.json` differ only as above. `Waves` now strikes the side of a ship that faces the blast, which matters only under `Riktad sköld`.
- **The editor (8 A):** `8`, `9`, V, F5, Ctrl+N and Esc; `Öppna`, `Spara`, `Provspela`; the decor's rows `Parallax`, `Färg` (`vit`, `fast blå`) and `Styrka`.
- **The bots:** `lätt` and `medel` have `"slings" : false` and their old aims; the computer's ships in Vågor and the missions never sling or bend (`Orders.tricks`, false in `Bots.computer`). A crew goes aboard only in a team mode on a level with mother ships (`Crews.java:35–37`), and `Moderskeppen` is the only such shipped level, so Belägringen's mother ship is as it was.
- **The start and the package:** nothing under `desktop/`, `tools/`, `build-logic/` or the root's build files differs, so `./gradlew run`, the progress file and `./gradlew :desktop:appImage` are as written. The folder was already `fysix2` in every command.
- **The picture in an ordinary match:** the changes in `GameScene`, `GameView`, `SceneBuilder`, `Radar`, `MapView`, `Dust` and `LevelMarks` draw shield parts, worn walls, wormholes and a crew's lines, none of which a shipped level has under `Modern` or `Klassisk` off `Moderskeppen`.

**Not checked:**
- Anything by running. The counts are worked out from the code's lists, as before, not pressed.
- That `lätt` and `medel` bots fly step for step as on `w9`. I read the two gates and the data, not the whole of `DuelBot`'s diff (593 lines). W9b's gate report says `check` and `soak` were green at `9425d1de`, whose code is `main`'s (only the README and documents differ); I did not run them.
- The Håll zonen lean (8 E: "about three matches in four") and Flykten's probe figures (part 3's box) on the merged build. They are W9's measurements. Their tests are unchanged and are in the `check` above; the figures were not measured again.
- The package from `main`: not built, its size not measured, `packageCheck` and `frameTime` not run on the merged build by anyone (W9b's gate report, "Not run at this gate").
- What an older settings file in `~/.fysix2/` shows for the new keys (`0112` says it gets them when no player uses them; not read in the code).
- The section 15 line numbers into code. Two were looked at: `DesktopLauncher.java:55` holds; N6's `SceneBuilder.java:402–410` is now `408–416`. Section 15 is left as the record of the earlier rounds, its worktree `fysix2-w9` is gone (`0122`).
- W9b's own protocol, and the older waves' protocols named in section 13.

**Findings for the builder:**
- **M1. The package of the build the customer plays has not been built or started.** **Brist.** *Answered by the builder on 2026-12-19:* `packageCheck` and `frameTime` were run at `76fffde8` in a clean worktree; the results are in `grindrapport.md`'s addendum, and part 5 above gives the sizes.
  - *What:* part 5 decides the gate, and its premise is that `packageCheck` starts the package on the builder's Mac. That was shown on W9's code. `docs/waves/W9b/grindrapport.md:21` says the task was not run at W9b's gate.
  - *Why it matters:* the customer would carry a package to a second Mac that no one has started. Run `./gradlew :desktop:packageCheck` on `main`, in a clean worktree, when the zip is made, and give the size.
- **M2. W9's gate report still names `226b2d8` as the build.** **Notering.** *Answered:* the report's addendum of 2026-12-19 says which build is played and which suites cover it.
  - *What:* `docs/waves/W9/grindrapport.md:3` and `:71` say the suites ran on `226b2d8` and the protocol was checked against it. I changed only this protocol.
  - *Why it matters:* the customer now plays `main`. The suites that cover that code are W9b's gate's, at `9425d1de`. The report should say so when it is next written, as `0122` does.
- **M3. The answers will name a commit that also holds W9b.** **Notering.** `0122` says so. A sound or a picture rated here is rated with W9b's additions in the build, and part 5's package carries W9b too.
- **M4. The customer can step into W9b by one key press.** **Notering.** `Regler` (one Left or two Right from `Modern`), `Bana` in Strid (one Left from `Dubbelstjärnan`) and a seat's `svår` each change what is judged. The notes say so at 2 A, 2 C and 8 E, and in the list at the top. If an answer looks odd, ask which rule set, level and bot level were on screen.
