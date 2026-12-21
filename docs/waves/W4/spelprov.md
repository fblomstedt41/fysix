# Playtest W4: everything affects everything

Two people at one computer, or you alone against bots. A third and fourth person with gamepads can take players 3 and 4 in part 3. About 40 minutes; a short version of 15 minutes is below. **All of it is optional.** The build goes on either way (`docs/adr/0037`), and anything you do not answer stays unconfirmed until you do. Answer in the chat whenever you like, for example "1 mostly, 2 just as well, T6 60 with 199 stones". Or write in `docs/waves/W4/spelprov-anteckningar.md`. A form to copy is in section 13, and the signature line is in section 14.

Written 2026-12-01 for commit `81e39d2`. If you play a later build, first ask the builder to check the key presses below against it.

| Part | Time |
|---|---|
| 1 Start, and a key for the bomb | 3 min |
| 2 Duels with every effect on | 12 min |
| 3 Four ships: the radar, the arrows, the busiest picture | 5 min |
| 4 Every effect at zero | 8 min |
| 5 Flight lab: stones and frame rate | 5 min |
| 6 Gamepad, if you have one | 3 min |
| 7 Asteroids | not possible in this build |
| 8 Questions | 5 min |

**Short version (15 min).** Part 1, one match of part 3, part 4 with one match, then questions 1 and 2. That answers the plan's two questions.

**W3 first?** W3's playtest (`docs/waves/W3/spelprov-protokoll.md`) is still open. If you do both, do W3 first, because this one assumes you know the duel. W3's protocol was written before shots, engines and explosions pushed things, so parts of it read differently now (F9).

**Decided in advance.**

- **Questions 1 and 2 decide the check.** They are the plan's human check for W4 (`docs/genomforandeplan.md`, W4), and nothing else decides it.
  - *Can the fight be read during explosions?* The answer is yes if everyone who played answers "always" or "mostly" to question 1. If two of you differ, the lower answer counts.
  - *Is the game as playable with every effect at zero?* The answer is yes only if question 2 is answered "just as well".
    - "Well enough" is a no to the plan's question. What you missed becomes fixes in this wave, and then question 2 is asked again, with two matches.
    - "No" also means FX_R14.16 ("fully playable with all at 0") is not met, although it is `klar` on tests today (F7).
- **Questions 3–5, T1–T9 and decisions A–G do not decide the check.** Their answers become fixes, changed starting values to try in the flight lab, or proposed changes to requirements. Say if any of them must be done before you sign.
  - "Good" or "okay" on question 3 accepts the explosion's sound. The builder changed that sound but could not hear it (`docs/adr/0038`, `0048`).
  - "Right" on question 4 accepts the builder's starting values for recoil, the jet, the waves and the bomb, as felt in play. "Too strong" or "too weak" gives a value to try.
- **T6 (frame rate) and T9 (asteroids) cannot close a requirement in this build** (F2, F1). They are kept as your readings.
- **No answer stops the build.** The W4 gate is passed only when you have answered questions 1 and 2 and signed section 14.

**The screen text is in Swedish.** Below, what you see on screen is written `like this`. Distances are in the game's unit e, and speeds in e/s. A fighter is 12 e long.

| On screen | Means |
|---|---|
| `Spela`, `Flyglabb`, `Inställningar`, `Avsluta` | Play, Flight lab, Settings, Quit |
| `Duell`: `Bana`, `Spelare 1`–`4`, `människa`, `bot`, `ingen`, `Starta` | Duel: level, player 1–4, a person, the bot, nobody, start |
| `Tvillingarna`, `Grottan` | the Twins, the Cave |
| `Paus`: `Fortsätt`, `Avbryt matchen` | Pause: continue, abort the match |
| `Styrning, spelare 1`, `Andra vapnet` | controls for player 1, second weapon (the bomb) |
| `Förvrängning`, `Skärmskak`, `Blixtar`, `Partiklar` | distortion (the bending), screen shake, flashes, particles |
| `Skrov`, `Sköld`, `Energi`, `Kanon (energi)` | hull, shield, energy, cannon (uses energy) |
| In the flight lab: `bilder/s`, `fria föremål` | frames a second, loose objects |

## 1. Start, and a key for the bomb (3 min)

1. Connect a gamepad first, if you have one.
2. Make sure the screen is awake and the sound is on.
3. In the folder `fysix2`, run:

   ```
   ./gradlew run 2>&1 | tee flygningar/spelprov-w4.log
   ```

The folder `flygningar/` (not in git) keeps the log and every duel and flight you play, for whoever reads your answers. On this computer the game opens full screen, because the saved settings say so.

**The saved settings on this computer are from before W4, and they give the bomb no key (F3).** Give it one for each player:

1. Choose `Inställningar` (Down twice, Enter), then `Styrning, spelare 1` (Up seven times, Enter).
2. Go Up five times to `Andra vapnet` and press Enter. Then press the key you want; we suggest the one to the right of full stop.
   - The line under the menu shows `Andra vapnet:` and the name the game gives the key. Note that name for T1.
3. Press Esc. Go Down once to `Styrning, spelare 2` and press Enter. Go Up five times, press Enter, then press R.
4. Press Esc twice. The settings are saved.

If `Andra vapnet` already shows a key, you can keep it.

| | Player 1 | Player 2 |
|---|---|---|
| Turn | Left and Right arrows | A and D |
| Thrust | Up arrow | W |
| Turn the nose against your motion | Down arrow | S |
| Fire the cannon | full stop | left Shift |
| **Drop a bomb** | your key from step 2 | R |
| Afterburner | comma | Q |
| Zoom all the way out while held | M | E |
| Pause | Esc | Esc |

**How the bomb works.**
- It is lobbed forward, 150 e/s faster than you are flying.
- It goes off after 2 s, or at once when it hits something.
- It costs 30 of your 100 energy, and you can have two in the air at once.
- The corner text does not show it.

## 2. Duels with every effect on (12 min)

**Setting up.**
- **Two people:** choose `Spela` (Enter), go Up once to `Starta`, press Enter. That gives the Twins, Modern rules, one match.
- **Alone:** in `Duell`, go Down seven times to `Spelare 2` and press Right (`bot`). Then go Down five times to `Starta` and press Enter. The bot never drops bombs.

**Four matches:** two on the Twins, then two in the Cave.
- To change level, in `Duell`: Down once, Right, then Up twice to `Starta`, and Enter.
- After a win, wait 1.5 s. Enter goes to the main menu; then Enter, Up, Enter starts the next match with the same choices.
- After a draw, Enter starts the next match at once.

Try each of these at least once:

- **Recoil and hits.** Fire a long burst while drifting. Each shot pushes you back about 2.7 e/s, and each hit pushes its target as much.
- **The jet.** Sit just behind the other ship while it thrusts. Its jet should push you away.
- **The bomb.** Drop one when the other ship is 300–1,000 e away. Its wave throws ships more than it hurts them. Watch what your own bomb does to you, and try one near a wall in the Cave.
- **An explosion.** Destroy the other ship close by. You should see a flash, sparks and smoke, and a ring that bends the picture as it spreads. Shrapnel flies out in the wreck's colour, and it can hit you. The screen shakes and you hear the explosion. A bomb's blast should be about three times as large, and sound deeper.
- **Small marks.** Scrape a wall gently, then hard: the sparks should follow your speed. A shot on your shield draws a short arc on the side it came from.
- **The busiest moment.** Can you see the ships and the shots the whole time? While the picture bends and shakes, do the corner text and the radar (bottom middle) stay still?

## 3. Four ships: the radar, the arrows, the busiest picture (5 min)

**Setting up.** In `Duell`:
1. Go Down once to `Bana`, and press Left or Right until it says `Tvillingarna`. (After part 2 that is Left once.)
2. Go Down nine times to `Spelare 3`, and press Left (`bot`).
3. Go Down three times to `Spelare 4`, and press Left (`bot`).
4. Go Down three times to `Starta`, and press Enter.

Alone, `Spelare 2` stays `bot`. Play one match.

When the ships are far apart, the picture splits into four panes.
- Each pane has a radar at the bottom middle. It shows the whole level, its planets, each ship as a dot in its colour, and a frame round what the pane shows.
- When your nearest enemy is outside your pane, an arrow in its colour at the edge points to it.

While you play:
- Glance at the radar in flight. Can you tell where everyone is without losing your own ship?
- Does the radar ever cover something you need? Think of this part, and of the Cave in part 2: a ship low over the floor, or a shot from below.
- Does the picture ever stutter or freeze?

## 4. Every effect at zero (8 min)

**Turning the effects off.**
1. From the main menu, choose `Inställningar` (Down twice, Enter).
2. Go Down six times to `Förvrängning`, and press Left four times, to 0 %.
3. Do the same on the next three rows: `Skärmskak`, `Blixtar` and `Partiklar`.
4. Press Esc. That saves the settings.

**Two matches**, with the four ships of part 3:
- one on the Twins: `Spela`, Up, Enter;
- one in the Cave: `Spela`, Down, Right, Up twice, Enter.

With the effects at zero there is no exhaust, flash, sparks, smoke, shake or bending. You see an explosion or a bomb's blast only by what it moves, and you hear it.

- Can you tell who is thrusting?
- Can you tell that a ship blew up, and where?
- Can you tell where a bomb went off, and how far its wave reached?

Answer question 2 now. Then set the four rows back to 100 % (Right four times on each), unless you prefer them lower.

## 5. Flight lab: stones and frame rate (5 min)

Choose `Flyglabb` (Down once, Enter).
- The arrows fly the ship.
- `1` puts a stone 150 e in front of your nose.
- `2` sets off an explosion there.
- Esc saves the flight and goes back to the menu.

At the top left, the third line shows `bilder/s` and the fourth shows `fria föremål`. The settings of part 4 do not reach the lab (F10).

1. Read `bilder/s` before you touch anything.
2. A stone circles your planet, 300 e above the ground. Fly into it gently. Does your ship bounce off it, rather than pass through?
3. Press `2` beside the stone. The ring should throw your ship hard as it passes. The stone is 400 times heavier, so it should hardly move.
4. Press `1` again and again, for two minutes or until `fria föremål` stops at 199.
   - Press while you drift, not while you thrust, and turn a little between presses. Otherwise you fly into your own stones.
   - The stones fall onto the planets and pile up. Do the piles lie still?
   - At the end, read `bilder/s` and the number of stones.
5. Press Esc.

## 6. Gamepad, if you have one (3 min)

In `Duell`, go Down ten times to `Spelare 3`, and press Left until it says `människa`. Then go Down six times to `Starta`, and press Enter. Play one match.

The gamepad flies player 3:
- the left stick points the way;
- the right trigger is thrust;
- A fires;
- B is the afterburner.

The gamepad has no button for the bomb (decision E). Does anything else work differently from the keyboard, or from W3?

## 7. Asteroids (not possible in this build)

At commit `81e39d2` no level has an asteroid, and the lab's stones cannot be destroyed (F1). So whether asteroids work as a weapon and as a tool (FX_R05.13) cannot be tried yet.

If the builder adds a level with asteroids before you play, the steps go here:
- shoot one until it bursts;
- push one into the other ship with your jet or a bomb;
- ram one into the other ship;
- hide behind one.

## 8. Questions

1. **The plan's first question.** During and just after explosions, could you follow the fight: where your ship was, where the others were, and who hit whom? (always / mostly / often lost track: when)
2. **The plan's second question.** With every effect at 0 %, could you play as well as with them on? (just as well / well enough, but I missed: what / no: what was missing)
3. How do the explosions sound, and can you tell a bomb's blast from a ship's by ear? (good / okay / disturbing: which / cannot tell them apart)
4. How do the pushes feel: recoil, hits, the jet, the waves and the bomb? (right / too strong: which / too weak: which / confusing: which)
5. Do the bomb and all the pushing make the duel more fun? (more fun / no difference / less fun: why)
6. What did you miss most, or what bothered you most? (one sentence is enough)

The checks:

- **T1 Bomb key.** Did both players' bombs work, and what name did the game show for player 1's key? (yes, name … / no: whose)
- **T2 How it looks.** At an explosion: the flash, sparks, smoke, shrapnel, shake and bending. At walls: the sparks. On the shield: the arcs. (right / too much: which / too little: which / not seen: which)
- **T3 On top and still.** Were the ships and shots always visible above the effects? Did the corner text, the radar and the arrows stay put while the picture bent and shook? (yes / no: what)
- **T4 Radar and arrows.** (read at a glance / only when I looked for it / not useful), and (covered nothing / covered: what, on which level)
- **T5 Your own bomb.** (never threw me / threw me, and that is fine / threw me, and that is a problem / destroyed me: how often)
- **T6 Frame rate.** In the lab: `bilder/s` at the start, and at the end with how many stones. In the duels: did the picture stutter or freeze? (never / sometimes: when, with how many ships)
- **T7 Stones.** Did your ship bounce off the stone, and did the piles lie still? (yes / no: what)
- **T8 Gamepad.** Which gamepad (make, wired or wireless), and did it work as in W3? Did the missing bomb button matter? (yes / partly: what / no gamepad)
- **T9 Asteroids**, only if a level has them. Could you use one as a weapon, and as a tool? (both / weapon only / tool only / neither: why)

## 9. Decisions you can give at any time

These are choices the builder made alone in W4, and they are listed for you. Until you answer, what is built stands.

- **A. The fighter carries the bomb** as its second weapon. It is the only ship until the ship classes of W8 (`docs/adr/0044`). (yes / no: …)
- **B. The bomb's values** are the builder's first guess:
  - lobbed at 150 e/s, with a 2 s fuse;
  - 30 energy a bomb, and two in the air at most;
  - a push of 6,000 that reaches 1,200 e;
  - at most 30 damage near its centre, where a fighter is thrown at about 540 e/s.

  Computed, not tried: if you drop one and fly on, it goes off about 300 e ahead of you and throws you back at about 400 e/s (F5). (as built / weaker / stronger / other: say what)
- **C. Shrapnel belongs to the wreck's player.** It can hit the ship that destroyed the wreck, and those hits count for the wreck's player (`0041`). An asteroid's shrapnel belongs to no one and can hit anyone (`0043`). You see this when you shoot a ship down close by. (yes / no: …)
- **D. Explosions come in three sizes** (`0048`).
  - Every fighter explodes alike, as small. A bomb's blast is about three times as large.
  - Medium and large explosions come only from heavier things, and a duel has none yet.

  The requirement says "scaled by the mass". (yes, three steps / no: they must follow the mass itself)
- **E. What does not use the bomb yet.** The gamepad has no button for it. The bot neither drops bombs nor allows for recoil (`0039`, `0044`). (fine for now / no: …)
- **F. Shots and shrapnel are pushed** by waves and jets as if they weighed at least 5. So a wave blows a shot aside instead of turning it round onto its owner (`0041`). You can hardly see this in play. (yes / no)
- **G. The collision search** tests every pair of ships and objects, not a grid. Under full load a step takes about a quarter of the time allowed (`0045`). FX_R04.22 asks for a grid. You cannot see this in play. (reword FX_R04.22 / build the grid / decide later)

---

*If you are playing, you need read no further, except the form in section 13 and the signature in section 14. No answer is written in below. The answers are yours, and are written in word for word only once you have given them.*

## 10. Traceability

Status as in `docs/krav/matris.md` at commit `81e39d2`. "Klar" means the requirement is done on tests; your answer is an impression on top of that.

| Item | Requirement or source | State |
|---|---|---|
| 1 | The plan's first W4 question; FX_R14.13 (the parts of an explosion), FX_R08.15 (shake), FX_R14.17 (ships and shots on top) | Waits for a person; the three requirements klar |
| 2 | The plan's second W4 question; FX_R14.16 (each effect 0–100 %, fully playable at 0) | Waits for a person; FX_R14.16 klar (F7) |
| 3 | FX_R14.13 (the sound scaled), FX_R15.02 (a sound for each event); `0038`, `0048` | FX_R14.13 klar; FX_R15.02 in progress (F6) |
| 4 | FX_R05.03, FX_R05.04 (hits, recoil), FX_R05.05 (jet), FX_R05.08, FX_R14.02 (waves), FX_R06.04.07 (bomb), FX_R06.07 (a ship's explosion); `0039`–`0042`, `0044` | FX_R05.03 in progress, the rest klar; the values are the builder's |
| 5, 6 | Open | – |
| T1 | FX_R06.04.07; FX_R02.05 (keys); `0044` | FX_R06.04.07 klar; FX_R02.05 in progress; F3, F4 |
| T2 | FX_R14.13, FX_R14.14 (wall sparks, shield marks), FX_R08.15, FX_R14.03, FX_R05.09 (shrapnel) | Klar |
| T3 | FX_R14.17, FX_R14.03 (the interface does not bend); `0048`, `0049` (the interface does not shake) | Klar |
| T4 | FX_R08.14 (radar and arrows); `0049` | In progress; goals come with W5 (F8) |
| T5 | FX_R06.04.07; `0044`, consequences | Klar; F5 |
| T6 | FX_R05.01, FX_R05.01.01–.03 (levels A, B and C at 60 frames a second); `0045`; FX_R19.01 (W9) | FX_R05.01 planned; the three in progress; F2 |
| T7 | FX_R01.03, FX_R04.20, FX_R05.13 (loose objects collide); `0051` | FX_R01.03 klar; FX_R04.20 and FX_R05.13 in progress |
| T8 | FX_R02.04, FX_R02.06 (W3); `0044` | In progress since W3 |
| T9 | FX_R05.13 (asteroids as weapon or tool), FX_R07.03.04 (the asteroid) | FX_R05.13 in progress; FX_R07.03.04 klar; F1 |
| A, B, E | FX_R06.04.07; `0039`, `0044` | The builder's choices |
| C | FX_R05.09; `0041`, `0043` | The builder's reading |
| D | FX_R14.05, FX_R14.13; `0048` | The builder's reading |
| F | FX_R05.02, FX_R14.02; `0041` | The builder's reading; FX_R05.02 in progress |
| G | FX_R04.22; `0045` | In progress |

**What this playtest can close.**
- Questions 1 and 2, with your signature, are the plan's human check for W4.
- T9 could close FX_R05.13, but only once a level has asteroids and the answer is "both".
- Nothing else can be closed here. The other requirements named are either klar already, or have parts that wait for later waves or for F1 and F2.

**How the answers are read.**

- Question 1 is confirmed by "always" or "mostly" from everyone who played. Question 2 is confirmed by "just as well".
- A person playing alone can answer question 1, because the plan does not ask for two people in W4. Say in the form who played.
- A "yes" to F or G is given without your own check, and is written that way (`docs/adr/0009`). So is a "yes" to D, unless you have seen a medium or large explosion.
- T6 is a reading, not a pass or fail.
  - Below 60 `bilder/s` in the lab, or stutter in duels, becomes a fix.
  - 60 or more confirms only what was on the screen.
- A general "yes" or "build on" does not answer the questions.
- **Where the answers go.** They are written into W4's gate report (`docs/waves/W4/grindrapport.md`, written at the gate) under "Beställarens svar", as `docs/adr/0009` says:
  - the question and the answer, word for word;
  - the date, and where the answer was given;
  - nothing beyond what the answer covers.

  You are told that the answer is written in, and where.
- **After the playtest.** The playtest leader reads your answers, the log and the recordings, and writes `docs/waves/W4/spelprov-resultat.md`. A duel's recording can be played back only by a program built from the same commit (`0050`); the recording names that commit.

## 11. What the builder cannot judge

- Whether the fight can be read during explosions, and whether the game is as playable with every effect at zero.
- How the explosions sound, together and apart. Whether a bomb's blast is heard as larger and deeper. Whether a dropped bomb should sound different from a shot (F6).
- Whether recoil, hits, the jet, the waves and the bomb feel right, and whether they make the duel more fun.
- How the flash, sparks, smoke, shrapnel, shake and bending look.
- Whether the radar can be read at a glance, and whether it covers anything (F8).
- The frame rate in the real window on this screen (F2).
- Whether asteroids work as a weapon and a tool (F1).
- Whether a gamepad still works, and whether the missing bomb button matters.
- What this keyboard calls the key to the right of full stop (F4).

The author of this protocol has read the code, the data and the documents. They have not run anything, started the program, seen the screen or heard anything.

## 12. For the builder: what was checked, and findings

**Scope.** Checked 2026-12-01 against commit `81e39d2`.
- **Nothing was run.** The gate suites were running in the repository, and I was asked not to start Gradle tasks. So no window was opened and nothing was heard.
- **Nothing in the repository was changed by me** except this file.
- **Not read:** the working tree's uncommitted changes in `session`, which are `DuelSessionTest.java` and a new `LockstepTrialTest.java`.

**Read.**
- Documents: the plan's W4 section; the W4 requirements in `krav.yaml` and `matris.md`; `docs/adr/0037`–`0051`; W3's protocol.
- Data: `assets/data/settings.json`, `tuning.json`, `ships/fighter.json`, `weapons/bomb.json`, `weapons/shrapnel.json`, and the four levels.
- On this computer: `~/.fysix2/settings.json`.
- Reports: `build/smoke/rapport.md` and `build/perf/rapport.md`.
- Code: as in the table below.

| Claim in the protocol | Where (read, not run) |
|---|---|
| Main menu: Down twice is `Inställningar`, Down once is `Flyglabb`; rows that cannot be chosen are skipped; Up from the top goes to the bottom | `GameFlow.java` 392–398; `MenuList.java` 37–44 |
| Settings: `Förvrängning` is six rows down; each effect moves in steps of 25 %; Esc saves | `SettingsEditor.java` 40–60, 99–102; `GameFlow.java` 342–346 |
| `Styrning, spelare 1` is seven rows up; `Andra vapnet` is five rows up from `Enhet`; Enter, then a key, binds it; Esc returns to that player's row | `SettingsEditor.java` 21, 55–60, 137–152; `GameFlow.java` 321–331, 347–353, 370–388; `Action.java` |
| The `Duell` rows, and that the choices are kept for the whole session | `DuelSetup.java` 80, 91–110; `GameFlow.java` 97–98 |
| The effect settings are read when a match starts | `GameView.java` 121–124 |
| The parts of an explosion; a bomb's blast is about three times as large (√(6,000 / 600)) | `GameView.java` 274–311; `bomb.json`; `tuning.json` (`explosion.referenceImpulse` 600) |
| Wall sparks; shield arcs | `GameView.java` 188–206 |
| The radar sits at the bottom middle and is 22 % of the pane; an arrow shows only for an enemy outside the pane | `Radar.java` 23, 76–78, 199–211 |
| At zero distortion no ring is drawn | `WaveRings.java` (no rings at strength 0) |
| The bomb leaves forward at 150 e/s plus the ship's velocity, and the gun recoils | `Combat.java` 118–144; `bomb.json`; `fighter.json` |
| A dropped bomb plays the shot's sound | `AudioDirector.java` 138 |
| The lab's keys and lines. It puts out stones of mass 400 and radius 14, 150 e ahead, with at most 199 loose objects | `Keys.java` 14–33; `LabHud.java` 44–58; `SandboxActions.java` 41–51; `tuning.json`; `SimConstants.java` 19 |
| The lab's rings ignore the settings, and the lab draws no flash, sparks or smoke | `LabSession.java` 272–278, 386–394, 427–433 |
| The gamepad has no bomb button | `GdxGamepads.java` 36–48 |
| Duels and flights are saved to `flygningar/` only when started by `./gradlew run` | `DesktopLauncher.java` 47–58; `desktop/build.gradle.kts` 53; `FlightFiles.java` 43, 64 |

**Computed, not run.**
- Recoil: 0.05 × 600 / 11 = 2.7 e/s a shot, so about 16 e/s for each second of fire (`0039`).
- The jet, 26 e behind a thrusting fighter: about 1 e/s a step (`0042`).
- The bomb: see F5.
- The radar against the Cave floor: see F8.

**Assumed.**
- That `tee` passes the game's log through. The game logs with `System.Logger` and no logging library is configured, so its lines go to the console.
- That libGDX names keys by their place on an American keyboard (F4).

**Not checked.**
- How long matches take now that there are bombs.
- Whether the gate suites now running include the window's smoke test.
- Whether `~/.fysix2/settings.json` will still be version 1 when the customer plays.

No obstacles (*Hinder*). Severity: **Brist** (flaw, to be fixed in the wave), **Notering** (note).

| No. | Severity | What | Where | Why it matters, and proposal |
|---|---|---|---|---|
| F1 | **Brist** | No asteroid can be met in the game. No level has one, and the lab's `1` puts out stones that cannot be destroyed (hull 0). So FX_R05.13's "as a weapon or a tool", which `0051` hands to the playtest, cannot be tried. Medium and large explosions (FX_R14.05) never occur in play either: a fighter weighs 11, and the medium size starts at 50 | `assets/levels/*.json` (`freeBodies`: only `flyglabb.json`'s `sten`, hull 0); `SandboxActions.java` 44–50; `0043`, Consequences | FX_R05.13 has no way to close in W4. Proposal: put asteroids in one duel level. Some should weigh under 50, so a jet or a bomb can move them, and some 50–500, so they explode as medium. Add a lab scene in which one is rammed into a ship, then add the steps to section 7. Or say in the gate report that FX_R05.13 waits for W5's levels |
| F2 | **Brist** | No person can see levels A, B and C at 60 frames a second, as `0045` expects. A duel shows no frame rate, and never comes near 2,000 shots or 20,000 particles. The lab shows `bilder/s`, but it holds at most 199 loose objects, has no weapons and draws only exhaust. The window's last smoke test (112 frames a second, two bots dueling) was run on 2026-11-30, before W4 | `0045`, Consequences and the addendum on level C; `LabHud.java` 47; `SimConstants.java` 19; `LabSession.java` 255–256; `build/smoke/rapport.md` | FX_R05.01.01–.03 cannot close in W4; T6 gives only a reading of level A in the lab. Proposal: a scripted run in the real window, like `:desktop:smoke`, that fills the three levels and reports frame times. FX_R19.01 needs one in W9 anyway. Or say in the gate report that the 60 frames wait for FX_R19.01. Either way, run the smoke test again at this gate |
| F3 | **Brist** | On this computer the bomb has no key. `~/.fysix2/settings.json` is settings version 1, written 2026-12-01 01:50, and has no `SECONDARY`. The migration to version 2 adds only the four effect shares, and the mapper maps only the keys in the file. Nothing on screen tells the player, because the corner text shows only the cannon | `~/.fysix2/settings.json`; `SettingsV1ToV2.java`; `InputMapper.java` 66–80; `GameView.java` 543–555, 573; `0044` ("Settings without a key for it leave it without one") | Anyone who saved settings before W4 has no bomb, and is not told why. Section 1 works round it. Proposal: when the file lacks an action, give it its shipped key if that key is free, with a test. Also show the second weapon in the corner text |
| F4 | Notering | Assumed, not checked: libGDX names keys by their place on an American keyboard. If so, the shipped `-` for player 1's bomb is the key right of 0, which is marked `+` on a Swedish keyboard. The key marked `-`, right of full stop, is then called `/` | `assets/data/settings.json` (`"SECONDARY" : "-"`); `Game.java` 74 (`Input.Keys.toString`) | On a Swedish keyboard, player 1's bomb could sit far from the other keys. Section 1 has the customer choose the key, and T1 asks what the game called it. If it is `/`, consider making that the default |
| F5 | Notering | Computed: a fighter that drops a bomb and flies on unchanged has the bomb go off about 314 e ahead (157 e/s apart for 2 s). The wave throws the fighter back at about 6,000 × (1 − 314/1,200) / 11 ≈ 400 e/s. Under Modern, hitting a wall head-on at that speed costs about (400 − 80) × 0.5 = 160, more than a fresh fighter's 150. A ship that flies into its own bomb after 0.5 s sets it off at once: about 545 e/s and 30 damage | `bomb.json`; `fighter.json`; `tuning.json` (`damage.wallFactor` 0.5); `Combat.java` 128–140; `Waves.java` 190 | The bomb may hurt its thrower more than its target, in the Cave above all. It could also be a fun rocket jump; only play will tell. Proposal: a lab scene for the flight-lab judge that drops a bomb at rest and at 300 e/s and measures the thrower's speed. T5 and decision B ask the customer |
| F6 | Notering | A dropped bomb plays the shot's sound: every `Fired` event starts `SHOT`, whatever the weapon. Damage from a wave or a stone plays no hit sound, because only `DamageCause.SHOT` does | `AudioDirector.java` 138–147 | FX_R15.02 says no two events share a sound. Question 3 may catch it. Proposal: give the bomb a sound of its own, or the customer accepts it as it is |
| F7 | Notering | FX_R14.16 is `klar` on tests, but the plan's human check asks the same thing. At zero distortion no ring is drawn at all. With flashes and particles at zero too, a bomb's blast leaves nothing on screen, only what it moves | `matris.md`, FX_R14.16; `WaveRings.java` (no rings at strength 0); `GameView.java` 286–303 | If question 2 is answered "no", FX_R14.16 is not met. Proposal: `kravrevisor` decides whether it stays `klar` before the customer answers |
| F8 | Notering | Computed from the code, for a pane split in two in the Cave. A ship at rest on the floor near its start is drawn about 29 % up the pane, in the middle (view 184 e, floor at y 100, camera held inside the level). The radar fills about 1–23 % of the pane's height, also in the middle. When the ship flies low at speed, the view grows. The floor below it then falls under the radar, and so does the ship itself within about 20 e of the floor | `Radar.java` 23, 76–78; `AutoZoom.java` (`wanted`); `Camera.java` 69–86; `grottan.json` | `0049` asks whether the radar covers what the player needs. Proposal: a render probe of a Cave pane with a ship on the floor, for the image reviewer. T4 asks the person |
| F9 | Notering | W3's protocol reads differently in a W4 build. Its decision C ("loose objects are not pushed until W4") is overtaken by `0039` and `0051`. In its section 4, shots now recoil and engines push what lies behind them, so a pile may behave differently | `docs/waves/W3/spelprov-protokoll.md` lines 88–96, 146 | The customer will play W3 on a later build. Proposal: bring W3's protocol up to date before the customer plays it |
| F10 | Notering | The lab ignores the distortion setting: its rings always bend at full strength | `LabSession.java` 427–433 (last argument `1`) | FX_R14.16 asks that the distortion can be set, and the lab is on the main menu. Proposal: pass the setting to the lab, or accept full strength for a tool |
| F11 | Notering | When this was written, `docs/waves/W4/` held only `bilder-lab-screen.md`. The telemetry analyst's and the flight-lab judge's questions for W4 are therefore not in this protocol | `docs/waves/W4/` | Add their questions when their reports come, as in W3. Likely candidates: the bot ignoring recoil (`0039`), and the bomb's effect on its thrower (F5) |

## 13. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W4/spelprov-anteckningar.md`.

```
Date:              Played by: (two people / alone / four)
Computer, screen:  (for example: MacBook, built-in screen, full screen)
Gamepad:           (make, wired or wireless / none)
1:
2:
3:
4:
5:
6:
T1 (and the name shown for player 1's bomb key):
T2:      T3:      T4:      T5:
T6 (bilder/s at the start; at the end, with how many stones; stutter in duels):
T7:      T8:      T9:
A:  B:  C:  D:  E:  F:  G:
Anything else:
```

## 14. Signature

This is the human check for W4 in `docs/genomforandeplan.md`: *Can the fight be read during explosions? Is the game as playable with every effect at zero?*

**Not signed.** Nothing in this protocol is approved.

```
Answered and signed by the customer: ______________________________

Date: ______________     Answers given in: (the chat / spelprov-anteckningar.md)
```

Only you sign. The gate report (`/vaggrind W4`) has the same line. If you answer in the chat, the builder copies your words into both places, as `docs/adr/0009` says, and tells you where.
