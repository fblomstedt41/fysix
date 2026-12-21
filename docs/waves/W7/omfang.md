# W7 Missions and tutorial: scope

**Goal** (`docs/genomforandeplan.md`, W7): missions that can be built in the game's own editor without programming, a tutorial a beginner gets through, and a campaign of ten missions that each lean on what makes the game its own. Written in English at the customer's request.

## What was built

| Part | Module | Commits | Decision |
|---|---|---|---|
| The mission format and missions in the simulation: goals, events with triggers, conditions and actions, counters, flags, timers, checkpoints, win and loss; groups an event sends in; bodies an event changes | `format`, `sim`, `client-core` | merged in `1ebb86c` | `docs/adr/0067` |
| Doors that events open and close; objects anchored, and objects put back; cargo and the tether | `format`, `sim`, `client-core`, `lab` | `9411803`, `fd4079a`, `3f6d67e`, `bc648a6`, `b9fd414`, `d68af2d`, `ed4769d` | `0068` |
| Stars by limits of time, fuel and damage; campaigns that open missions; progress per player; the message board; the map; aerobatics; a mission recorded | `format`, `sim`, `session`, `client-core` | `e05fa6f`, `3824de2`, `8ff637d`, `56e6119`, `1a03935`, `e09d256`, `0bc4a49` | `0070` |
| The mission editor: the mission's forms, objects chosen by a click, the check, test play with a panel, an event set off by hand, test play from a checkpoint | `editor-core`, `client-core`, `client-gdx` | merged in `4dcb271` | `0071` |
| W6's gate merged in; level format 7 with W7's fields; tuning format 7 | `format`, `sim` | `3dfaa90`, `3093d3a` | `0072` |
| The tutorial Övningen, the missions Slungan, Snålskjuts and Budet, the campaign Stjärnvägen, and the scripted pilot that plays every shipped mission, with the walks and the chaos run over them | `assets`, `client-core` (tests) | `f32fbcb`, `5682d44`, `acef78a` | `0073` |
| The campaign tool in the editor | `format`, `editor-core`, `client-core` | merged in `8fd81e2` | `0074` |
| The missions Bogseringen, Samlaren, Bärgning and Kometen | `assets`, `client-core` (tests) | merged in `1b161b7` | `0075` |
| The missions Krökta skott, Rivningen and Tjuven | `assets`, `client-core` (tests) | merged in `b99de43` | `0076` |
| What the gate's reviews found, fixed: the missions' shortcuts closed and each kept as a test; lists that fit their windows, measured by tests; a mission's menus (start again, try again, the next mission, star limits shown, one rule set); one stunt for a landing and no put-back under a body; an old profile's keys; tests the three audits asked for | all | see `grindrapport.md` | `0077`, `0078`, addenda of `0067`–`0076` |

## Reviews during the wave

The mission core and the objects each had an independent architecture and requirements review (`arkitektur-uppdrag.md`, `krav-uppdrag.md`, `arkitektur-foremal.md`, `krav-foremal.md`) and the tether a physics review (`flyglabb-vajer.md`). Parts A and B and the campaign tool were first reviewed by their own builders (`arkitektur-spela.md`, `krav-spela.md`, `arkitektur-editor.md`, `krav-editor.md`, `arkitektur-kampanj.md`, `krav-kampanj.md`); those are not independent, and the gate's reviews went over the same ground again. The gate's own reviews, in up to three rounds, are listed in `grindrapport.md`.

## What is larger than the wave

| Requirement | Built in W7 | What remains | Comes |
|---|---|---|---|
| FX_R02.16 | The tutorial in six steps, each told on the board and reached only by doing it; played through by a script | Whether it teaches: the plan's human check, a beginner without help. The brake step can be made without the brake, and the first step is a target to shoot (`0073`, questions 2 and 11) | The customer's playtest |
| FX_R01.11 | Missions built with the editor's forms; the shipped missions open, check and save in it byte for byte | The plan's second human check: a person builds a mission with three goals and two events | The customer's playtest |
| FX_R09.16 | The tutorial and a campaign of ten missions, each won by a scripted pilot with three stars | "Byggda i den egna editorn": the files were written by the builders and are in the form the editor saves (`0073`, question 1); whether they are fair and rise in difficulty for a person | The customer's answer and playtest |
| FX_R07.13 | Objects and cargo put back | Flags and balls of the team modes | W8 |
| FX_R09.01.03 | The mode Mission for one player | Missions for two to four players (FX_R09.12) | W8 |
| FX_R10.01 | A mission is a file of its own beside its level | Whether it should lie in the level's file (`0067`, question 1) | The customer's answer |
| FX_R10.04, FX_R10.04.32 | Every action but music | The action that changes the music | W9 |
| FX_R10.09 | Checkpoints saved and started from | Where the ship starts from a checkpoint (`0067`, question 2) | The customer's answer |

## What a test cannot tell

Whether a beginner gets through the tutorial without help, and whether a person can build a mission in the editor's window (the plan's two human checks); whether the ten missions can be flown by hand, are fair, and rise in difficulty, since every one is shown won only by a scripted pilot with a machine's timing; whether the star limits and the clocks are fair; how the board's typing sounds; how the tether, the doors, the new zones and the map look in motion. These are for the playtest (`spelprov.md`).
