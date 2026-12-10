# 0085 W8's part D merged

**Status:** in force, with an addendum on the free places' order (2026-12-10, `0096`). 2026-12-09. Wave W8: part D (`0082`, the ranking list, the tournament and the named bots) merged onto parts A and B (`0083`). Changes no `api` package and no file format beyond what `0082` brought; decides where the grudge meets a team mode's priority target, and how the bots of a team mode's free places are named. Written in English at the customer's request. (`0084` is the mother ship's, part C, built at the same time.)

## Context

W8's part D was built on part A alone (`d057491`), on its own branch to `f2e7b2c`, while part B was built and then merged with part A on branch `w8` (`ead8dbb`, `0083`). Part D left two seams for part B: its one changed line in the duel bot's `think`, and the ranking rule written for any sides, with no team match to test it. Part B had left the duel bot's target to a team mode's priority, and filled a team match's free places with bots. This note records how the two were joined (merge commit `3570482`), what was decided where they met, and what was measured after.

## Decisions

### Where the parts met, and how each was resolved

Of the 18 files both sides changed, git merged 10 by itself: `DuelSetup`, `GameData`, `GameFlow`, `GameView`, `TextWalkTest`, `RenderProbe`, `Formats`, `FormatVersion`, `krav.yaml` and `material.md`. It stopped at 8:

| File | The conflict | Resolved |
|---|---|---|
| `DuelBot` | `think`'s target line: part D's `grudged(view, slot, nearestEnemy(...))` against part B's nearest followed by the team's priority target | Both: the grudge first, then the priority target, which wins (below) |
| `sv.json`, `en.json` | Both parts added keys at the end of the file | Both parts' keys, part B's then part D's; no key twice |
| `GameMatch` | The end of the constructor: part B shows only the seats' slots in the display and adds `seated` and `timed`; part D names every slot and keeps the names for the results | Both: every slot's name is kept (`names`), the free places' too, and the display is given the seats' slots and their names only, as part B drew it |
| `granssnitt.md` | The row `FormatVersion`: level 8 and one tuning 8 (A and B) against part D's four new formats | One row: level 8, tuning 8, and the four formats of `0082` |
| `moduler.md` | The rows `format`, `sim`, `ai`, `session` and `client-core`, each with each side's words | Each row with both sides' words, and this note's in `ai` and `client-core` |
| `kravspecifikation.md`, `matris.md` | Generated | Generated again (`kravGenerate`) |

Four meetings git did not see, each of which would have broken a team match with free places:

- **`DuelSetup`** held its seats' bot names in an array of the four seats, while part B's places are twenty, and the free places' bots are bots; `botNameOf` of a free place would have read past the array's end. Both sides had also added the constant `SEATS = 4`, and git kept both, which does not compile. One `SEATS`; the free places are named as below.
- **`GameMatch.names`** looked up each slot's profile among the four seats' profiles, past the end for a free place. A free place has no profile.
- **The display** (`GameView.dress`) was handed part D's names of every slot, but part B gives it the seats' slots only.
- **The results' title** of a team mode played all against all named a free place's winner "Bot 5"; it now names the winner as the duel does, "Esme (bot) vann" and then the points, and a profile by its name.

### The grudge and the team's priority target

`think` now reads:

```java
target = grudged(view, slot, nearestEnemy(view, slot, ship, null));
TeamStatus teams = view.teams();
if (teams.on()) {
  int first = TeamTasks.priorityTarget(view, slot, ship, teams, values);
  target = first >= 0 ? first : target;
}
```

**A team mode's priority target beats a grudge.** The priority target is a ship of the other team that carries the bot's own flag, pulls the ball, or carries crystals within notice (`0081`): what decides the match. A grudge is a character's preference among ships that otherwise weigh the same; a bot that let a flag carrier go home to chase the one that shot it down would lose its team the match. When no ship carries anything, the grudge still chooses among the other team's ships, as in a duel. The bot keeps its grudge while it chases a carrier, and takes it up again once no one carries anything.

Shown by `PersonalityTest.inATeamModeABotKeepsItsGrudgeButTheShipCarryingItsTeamsFlagComesFirst`, at each of the three difficulty levels: in a Strid of two teams, the bot of team 0 with a grudge against the farther of two ships of team 1 shoots that one down first; with a grudge against the nearer one while the farther carries team 0's flag (the bot's view of the world altered to say so), it shoots the carrier down first, before both the grudge and the nearest, and still remembers who shot it down. The planted fault, the grudge applied after the priority target, failed it at the first level: the nearer ship, the grudge, was shot down first.

The guard behaviour, which only computer ships have (`0065`), still comes after both; no named bot guards.

### How the bots are named and seated, mode by mode

Every bot that fights is part A's duel bot with all its class carries and its equipment, made by `Bots.rival` with a named bot's personality and memory (`0082`), and told the match's events:

| Mode | Whose bots | Name | Personality |
|---|---|---|---|
| Duell | The seats' | The seat's named bot: seat 1 Ada, 2 Bruno, 3 Cleo, 4 Dag | Its own |
| Lopp, Lopp först i mål | The seats' | The seat's, "bot Bruno" in the setup | None: the racing bot (`0082`) |
| Vågor | The seats' | The seat's | Its own |
| Uppdrag | The one seat that flies, when it is a bot: the racing bot, as before | The seat's, in the display | None |
| Strid, Erövra flaggan, Samlarkamp, Boll, Håll zonen | The seats' | The seat's | Its own |
| The same five | The free places' (`0081`) | The named bots no seat's bot has, in the data's order; then the list again, each name with its number | The named bot's whose name it bears |
| A tournament's match (a duel) | Its entrants' | The one entered | Its own |

The computer's ships of Vågor and of a mission are the level's enemies, not opponents in the players' places: they fly `Bots.computer` (`0065`), unnamed, as before.

**More than eight bots.** Strid holds up to sixteen ships. The free places take, in order of place, the eight names the seats' bots do not have, then the eight again as "Ada 2", "Bruno 2" and so on: sixteen bots, no two of one name. With a bot in seat 3 (Cleo) and two people, a Strid of sixteen names its fourteen bots Cleo, then Ada, Bruno, Dag, Esme, Frej, Gry, Holger, Ada 2, Bruno 2, Cleo 2, Dag 2, Esme 2, Frej 2. "Cleo 2" flies with Cleo's aggression and caution under its own name. A number after a name is the same in both languages and needs no text. The free places' bots fly the fighter with its afterburner and a full magazine, as `0083` decided, and are drawn as part B drew them, with no display of their own; their names show in the results, a row each, and in the title when one wins a Strid of all against all.

`DuelSetup.botNameOf` gives a place's name and `botPersonalityOf` the named bot whose traits it flies with. Shown by `RivalsInTheGameTest.theFreePlacesOfATeamModeAreNamedOpponentsTooEachNameOnceAndThenNumbered`: the Strid of sixteen above, its fourteen names, fourteen named opponents, "Cleo 2" flying Cleo's personality, and a free place's bot that remembers who shot it down within a minute. Planted faults: the second round without numbers (the names repeat: failed), and only the seats' bots made rivals (one rival of fourteen: failed).

### The ranking with the team modes

The rule of `0082` was written for sides: each pair of profiles on different sides is one game, teammates are not rated against each other, and the winning side is the match's winner. A team mode's sides are its teams, and the match's winner is the winning team (a Strid of all against all: every ship its own team, as in a duel). The game passes each profile's team, so the rule holds unchanged.

Shown by `TournamentGameTest.aTeamMatchRanksEachProfileAgainstTheProfilesOfTheOtherTeamNotItsTeammates`: three profiles and a bot in a Strid of two teams, Anna (1100) and Carl (new) on the red team, Bo (1000) and the bot "Dag" (hard) on the blue. The people fly nothing; the bot shoots the red ships down, and blue wins 0 - 3. Anna loses to Bo, −20 and +20; Carl loses to Bo, −16 and +16: Anna 1080, Bo 1036, Carl 984, each with one ranked match more. Rating teammates against each other would have given Anna 1076 and Carl 988: with that rule planted (the same side not skipped), the test failed, as did `RankingTest`'s draw test.

### The tournament with part A's classes

A tournament's match stays a duel of one match in the fighter with its afterburner and full bombs (`0082`): `DuelSetup.tournamentMatch` sets each entrant's seat to the first choice of part A's row, the fighter and its afterburner. It does not touch the player's own setup, whose class row keeps what was chosen; the tournament's setup is a setup of its own, put back after the match. No conflict.

### The recordings

A recording names a bot by its level (`easy`, `medium`, `hard`) or as the racing bot, never by name, and records every slot's controls, the bots' too, so it plays back without bots (`0063`). Part A's class (the fifth field of a slot) and part B's team (the sixth, in a team mode) are unchanged by part D, and neither the recording nor the playback reads a name or a personality: `DuelRecording` and `session` are untouched by the merge. `TeamGameTest`'s flag match and `TeamClassesGameTest`'s, whose free places are now flown by named rivals, are recorded with each slot's class and team and play back to the same end.

## Checks after the merge

- **The balance** (`./gradlew :ai:slowTest`, 13 min 25 s; its five test classes pass) gave every table again, number for number. `ClassBalanceTest` (24 s) and `TeamBalanceTest` (658 s) fly their own bots, the neutral `Bots.duel`, whose grudge is never set and whose team target is part B's as before:
  - `ClassBalanceTest`, as `0080` and `0083`: scout against fighter 15–19 (6 drawn, 45.0 %), against bomber 16–19 (5, 46.3 %), against defender 17–20 (3, 46.3 %); fighter against bomber 14–18 (8, 45.0 %), against defender 22–14 (4, 60.0 %); bomber against defender 18–17 (5, 51.2 %).
  - `TeamBalanceTest`, as `0081` and `0083`: all fifteen rows the same, team 0's share between 48.4 % (Brunnarna, ball) and 54.0 % (Fyrklövern, battle).
  - `BotLadderTest`, as `0063`: medium beat easy 38 of 40, hard beat medium 36, hard beat easy 40. `EnemyLadderTest` passed.
  - `PersonalityTest`'s seeded duels, as `0082`: close quarters 16.5 %, 16.7 %, 5.6 % and 29.6 %; slot 0 firing from 460, 591, 640 and 472 e.
- **The soak** (`./gradlew soak`, 9 min 26 s): 1 000 matches, 17 034 797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems: W7's headline.
- **The reference sums** did not move: `DeterminismTest` `f4e9a937045e0a77`, `MatchDeterminismTest` `67babce9189b0f90`, `flight.replay` `65d12372cebf7c6f`. The merge changes nothing in `sim` or `session`, and `MatchDeterminismTest` flies `Bots.duel`.
- **The flight lab** (`./gradlew labb`): 68 of 68 requirements met, 6 of 6 guide values within tolerance, as `0083`.
- **The texts:** both parts' keys are in both languages, and `TextWalkTest` and `TextKeysTest` pass: every key is reached by a screen or accounted for. The merge adds no key: a free place's number after a name is no text.
- **The images** (`./gradlew :client-gdx:renderTest`, after `renderProbe`): 49 tests, 6 failed, each an approved image that had moved before this merge, by the same number of pixels: `lab-screen.png` (127, tuning 8's rows, `0083`), `editor.png` (8 252), `editor-mission.png` (8 381), `editor-campaign.png` (8 417) and `editor-campaign-long.png` (8 417) (part B's tools, `0083`), and `game-menu.png` (2 594, part D's row "Turnering", `0082`). The other 24 references are byte for byte what the probe draws, `game-setup.png` among them. No reference is changed here. New probe images, not references: `game-ranking.png` and `game-tournament.png` (part D) beside part A's and B's.
- **Planted faults** (each caught, then put back): the grudge applied after the team's priority target (`PersonalityTest`'s team test: the nearer ship, the grudge, shot down first); teammates rated against each other (`TournamentGameTest`'s team match and `RankingTest`'s draw test failed); the free places' second round without numbers, and only the seats' bots made named opponents (`RivalsInTheGameTest`'s free-place test failed for each).
- **`quick`:** 2 min 13 s on this machine with every test run again (`cleanTest quick --no-build-cache`, nothing to compile), over its 90 s, as before the merge; the three new tests take 1.5 s of it. Not changed here.

## Consequences

- **Statuses:** none changed. FX_R12.09, FX_R13.11 and FX_R13.07 stay done, FX_R12.09 now shown in the team modes too.
- **The game's team bots fly with personality** where `0083` had them fly neutral: a cautious one (Cleo, Gry, Bruno) turns away from a ship it attacks that comes too near, a flag carrier too. `TeamBalanceTest` measures neutral `Bots.duel` and does not show what that does to a team.
- **`0082`'s "not built: the team modes"** is built here; its table of measurements and its planted faults stand. `0083`'s line that every bot of a seat or a free place flies `Bots.duel` now reads `Bots.rival`, which with a neutral personality flies as `Bots.duel` does.

### What only a person can judge

Whether sixteen bots with eight names and their numbers read well in the results; whether a cautious bot that turns away from a flag carrier is a character or a weak teammate; whether a grudge should ever beat a flag carrier.

## Addendum, 2026-12-10: the free places' order (`0096`)

The free places no longer take the named bots in the data's order but in the order the named opponents' file gives for them, `teamOrder` (format 2), which deals the bots to the two teams so that one person with bots does not always face the same four (telemetry W8 round 2, D4). The rule is otherwise as above: the names no seat's bot has, then the list again, each with its number. A file of format 1 gets its bots' order, the seating described above.
