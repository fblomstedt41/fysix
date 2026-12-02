# 0066 The editor's paths, groups, waves and behaviours, and the rest of W6

**Status:** in force. 2026-12-02. Wave W6, its last part. Written in English at the customer's request.

## Context

`0065` built the computer ships, their behaviours, the four enemy types and the mode Waves, and left for this part:

- **FX_R11.23:** the editor's tool for drawing paths that ships can follow;
- **FX_R11.22:** the editor's tool for composing groups of ships that a wave, and in W7 an event, can send in; and the editing of the level's waves;
- **FX_R12.07, its editor half:** choosing a ship's behaviour in the window, with what it names chosen from the level's objects;
- **FX_R12.02:** the pairs of the priority order no test set against each other;
- the two things its reviews found unshown: that the enemies' difficulty chosen in the setup reaches their pilots, and how the game draws a computer ship;
- **`SimEvent.WaveBegan`,** which nothing in the game used.

## Decisions

### The priority order (FX_R12.02)

- **Two pairs are now shown at every level:** keeping out of a crash wins over dodging fire, and dodging fire wins over going to a pad for repair (`BotPriorityTest`).
- **How:** at each step of a match, a bot thinking for the first time is shown the world as the simulation has it, and the same world with its shield gone and a shot coming down on it (`AlteredView`, a test's view that adds shots and sets one ship's hull and shield). So each moment is judged with one behaviour and with both, and nothing the bot remembers decides it.
  - falling toward a planet: while the path is safe it dodges the shot, sideways; once the path ends on the planet it keeps out of the crash, upward, though the shot still comes;
  - its hull set low in the cave with a repair pad: it goes to the pad; with the shot as well, it dodges first.
- **Planted faults:** with the crash and the dodge swapped in `DuelBot.think`, the first test fails; with the dodge and the service swapped, the second. Both were caught.
- **With the pairs of `0063` and `0065`** the whole order is shown, one step against the next: crash over shots, shots over service, service over attack (`0063`), a task or an attack over patrol (the tasks of `0065` never patrol while there is a path; a bot with no one to fight patrols). FX_R12.02 is set to `klar`.

### What `0065`'s reviews found unshown

- **The enemies' difficulty chosen in the setup reaches their pilots** (`WavesGameTest.theEnemiesDifficultyChosenInTheSetupIsTheOneTheirPilotsFlyAt`). The game is given bots' data whose hard level thinks again only every two seconds (the slowest the format allows). A drone of a level of the player's own is flown for six seconds with "svåra" chosen, then with "medel", and its recorded controls are read: the hard pilot changed its turn, thrust and aim at most three times, the medium pilot some forty. A planted fault flying the computer's ships always at medium, the one `0065`'s audit found unnoticed, now fails it.
- **A computer ship is drawn with its class's outline in the embers' colour** (`WavesGameTest.aComputerShipIsDrawnWithItsClassesOutlineInTheEmbersColour`). Before the wave no closed outline of the pane is in the embers' colour; with the drone in play exactly one is, and its sides, each as a share of the first, are the drone's within 1 %. Three planted faults were caught: the player's outline for the computer's ship (the fighter's sides differ by 7 %), the player's colour, and no computer ship drawn.
