# Release 1.0: the closing list

What the customer approves at the end of the release (the plan's step 6). About ten minutes to read. Written in English at the customer's request; requirement IDs refer to `docs/krav/krav.yaml`.

**Approved by the customer on 2026-12-22, without a play session: every line of part (b) "utan egen kontroll".** The question and the answer are quoted word for word below and in the release gate. What follows was written before the approval and is unchanged.

Before the approval, nothing on this list was approved. The builder has decided every open question on the customer's mandate of 2026-12-21 (`docs/adr/0131`). What only a person can judge is not decided there; it is here. Each line is either answered by the customer in the play session (part a) or accepted by the customer "utan egen kontroll", on the builder's account (part b). The customer's approval of this list is quoted word for word in the release gate, `docs/release/1.0/grindrapport.md` (`docs/adr/0009`). Only then do the requirements below become `klar`.

## (a) Answered in the play session

**Not played.** The customer chose to approve the list without the play session (answer below), so no line was answered here and every requirement stays in part (b).

| Session part | Question | Customer's answer, word for word | Requirements |
|---|---|---|---|
| 1. Start and main menu with the demo behind; fonts and look | | | |
| 2. The flight lab: steering and gravity | | | |
| 3. A duel against a bot: the new display, the radar, sound and music | | | |
| 4. The tutorial, the first minutes | | | |
| 5. A look in the editor | | | |
| 6. Settings: text size, window size, English | | | |

A requirement answered here leaves part (b). One the session does not reach stays in part (b).

## (b) Closed without the customer's own check (`utan egen kontroll`)

Each line says what the customer accepts. "Session" names the part of the play session that may answer it instead; if it does, part (a) governs.

### Feel and fun

| Req. | What is accepted | Session |
|---|---|---|
| FX_R01.01 | The ship turns at once and glides under inertia, as the flight lab's turn and thrust tests measure. | 2 |
| FX_R01.02 | Gravity is the mechanic that most shapes flight and can be used for speed and course, as the levels' gravity roles and the sling tests show. | 2, 3 |
| FX_R01.06 | Feel goes before physics: the values in `assets/data` are tuned for play, not to scale. | 2 |

### Sound and music

| Req. | What is accepted | Session |
|---|---|---|
| FX_R15.04 | Gravity's low tone rises with the pull at the ship, as its tests show; how it sounds is not checked. | 3 |
| FX_R15.05 | A passing wave gives a thump and dips the other sound briefly, as tested. | 3 |
| FX_R15.06 | The music moves between calm, tension and battle, and the level chooses it. | 3 |
| FX_R14.15 | A good sling and speed over the soft cap show as speed lines and a rising tone. | 3 |

### Look and reading

| Req. | What is accepted | Session |
|---|---|---|
| FX_R14.19 | Line art on dark, at most eight colours; players and teams differ by colour and shape (palette B, `docs/adr/0099`). | 3 |
| FX_R14.10 | The background grid bends toward bodies by their pull and ripples with waves. | 3 |
| FX_R16.16 | Menus, display, results and the editor's panel share one look through the glow (the cockpit look, `docs/adr/0123`–`0130`). | 1, 3, 5 |
| FX_R16.17 | Audiowide and Titillium Web, free licences, shipped and named in the credits; sharp at every text size. | 1, 6 |
| FX_R16.18 | Every screen gone through in Swedish and English, fitting from 1024 × 640; the one overlap at 200 % text with four players is accepted (`docs/adr/0131`, W9.V4). | 1, 6 |
| FX_R16.20 | Text over the world has a backdrop that keeps it readable. | 3 |
| FX_R16.21 | The menus show the chosen row clearly, split the setup into the match and a card per player, show tables in columns and a picture of the level or ship (new requirement, kravförslag 4). | 1 |
| FX_R16.10 | The colour choices for reduced colour vision, fewer flashes, and hold or toggle work as their tests show; no person with reduced colour vision has tried them. | 6 |
| FX_R14.16 | Each effect goes from 0 to 100 % on its own, and the game is fully playable with all of them at 0. | 6 |

### Window, package and frame rate

| Req. | What is accepted | Session |
|---|---|---|
| FX_R16.07 | Window and full screen without changing the screen's resolution. | 1, 6 |
| FX_R16.06 | Each setting takes effect; in the window: each window size, window or full screen, and vsync on and off, as chosen in the settings (the sizes and their limits are tested; the window itself is not). | 6 |
| FX_R19.08 | The package carries its own Java; it has started from an empty folder on this Mac (`packageCheck`), not on another computer. | 1 |
| FX_R19.01 | The frame-time measurement on the release candidate is the proof of 60 fps (`docs/adr/0131`, REL.17). | – |
| FX_R05.01, FX_R05.01.01, FX_R05.01.02, FX_R05.01.03 | Levels A, B and C at their full counts hold 60 fps, as the same measurement shows. | – |

### Several people and gamepads

| Req. | What is accepted | Session |
|---|---|---|
| FX_R01.04 | Several players at one computer, as tested; not played by several people. | – |
| FX_R02.06 | Two share a keyboard; up to four play on gamepads. Gamepads are untried with real hardware and the release notes say so (answer 7 of 2026-12-21). | – |
| FX_R02.04 | A gamepad gives stepless thrust and steers by left/right or "point there", on its tests only, untried with real hardware. | – |
| FX_R03.13 | A mother ship flown by two, a helm and a gunner, as tested; not flown by two people. | – |

### Editor, missions and the tutorial

| Req. | What is accepted | Session |
|---|---|---|
| FX_R01.05 | Levels are built in the editor without programming. | 5 |
| FX_R11.01 | The editor is in the game; switching to test play and back takes under two seconds, and test play starts anywhere. | 5 |
| FX_R01.11 | Missions are built in the editor without programming. | 5 |
| FX_R02.16 | The tutorial teaches turning, thrust, brake, hover, orbit and sling, one step at a time; no beginner has tried it. | 4 |
| FX_R11.20 | The ship editor makes ship shapes and classes, as tested. | – |

### The rest of play

| Req. | What is accepted | Session |
|---|---|---|
| FX_R05.13 | Asteroids and loose matter move by shot, jet, wave and push, and can be used as weapon or tool. | – |
| FX_R07.02 | Levels from one screen to 100,000 e play the same at any size. | – |
| FX_R13.12 | Looks that change nothing in play unlock by stars and stunts. | – |
| FX_R07.03.15 | Wormholes move things with their speed kept; no shipped level has a pair. | – |
| FX_R07.07 | Walls that wear under shots, blasts and ships; no shipped level has one. | – |
| FX_R12.05 | At the hardest level bots use slings and shots bent by gravity. | – |

### The project

| Req. | What is accepted | Session |
|---|---|---|
| FX_R18.11 | No unused dependency or code, as the reviews found. | – |

### Other judgements carried from the waves

Not requirements of their own; each is a row of `docs/adr/0131`.

| Row | What is accepted | Session |
|---|---|---|
| W1.Q5, W1.Q6, W1.Q8, W2.O1, ADR0017.44 | The ship's size on screen, the camera that holds the ship in the middle and stops at the level's edge, the zoom near a planet, and a smooth picture. | 2, 3 |
| W1.Q9 | What the customer missed most: asked as the play session's open question. | 6 |
| W4.C1, ADR0038.1 | The explosion's pitch falling to 95 Hz. | 3 |
| W5.O2 | Bastionerna's camp for two people; bots broke it 0 times. | – |
| ADR0054.2 | Solvinden is fair with its wind at 1,200 e/s. | – |
| W7.73.8, W7.77.10 | The missions' star limits and clocks are fair by hand; the tutorial's length. | 4 (the tutorial's length only) |
| W9.O1 | The start side's lean in Håll zonen (62–74 % on four of six rows) is acceptable; named in the release notes. | – |
| ADR0129.1 | The setup's picture of the level or ship helps. | 1 |
| W6.O7 | A stranded player in Vågor notices being brought back. | – |
| W2.O6 | Landing on a moving moon is harder, as meant. | – |
| W9b.L1 | Shield arcs, wormhole mouths and the exit flash read in play. | – |
| PLAN.8e | A beginner understands the game; no beginner has tried. | 4 |
| Image notes | The 14 image notes named in `docs/adr/0131` ("Image-review notes"); the other 264 are accepted there as a group. | 1, 3, 5 |

## The customer's approval

Asked in the chat on 2026-12-22, after the customer wrote "kör release". The question, word for word:

> Releasen kräver ditt uttryckliga godkännande av stängningslistan docs/release/1.0/beslut.md: cirka 50 krav och omdömen som bara en människa kan avgöra (känsla, ljud, utseende, handkontroll med mera). Jag får inte godkänna den åt dig. Godkänner du listan?

The options offered were "Godkänner, utan spelpass" ("Hela listan stängs ”utan egen kontroll”, på min redovisning. Din fråga och ditt svar citeras ordagrant i grindrapporten och versionsanteckningarna säger att ingen människa provat det."), "Jag spelar först" and "Nej". The customer's answer, word for word:

> Godkänner, utan spelpass

So every line of part (b) is accepted **utan egen kontroll**: the customer has not played, heard or looked at any of it for this release. The lines that rest on a measurement (FX_R19.01 and FX_R05.01 with its three parts: the frame time) become `klar` only if that measurement passes; the approval accepts the measurement as the proof, not a result it has not given. Run 2 of the frame time passed under load, not with nothing else running, and the customer accepted it in a third question, quoted in the release gate ("Ja, körning 2 räknas").
