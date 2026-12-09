# 0082 Ranking, tournament and the bots' personality

**Status:** in force, with an addendum after the merge with parts A and B (2026-12-09, `0085`). 2026-12-09. Wave W8, part D. Adds four file formats to `format.api` (`RankingDef`, `StandingsDef`, `PersonalitiesDef`, `TournamentDef`, each version 1), adds to `ai.api` (`Bots.rival`, `Rival`) and to `clientcore.api` (`HomeFiles.delete`). Written in English at the customer's request.

## Context

W8's plan (`docs/genomforandeplan.md`, "W8 Lag, lägen och skepp") brings, besides the team modes and the ships, a local ranking list and a tournament. The requirements of this part:

- **FX_R13.11** (Ska): a local ranking list between profiles lasts between sessions and is updated after every match.
- **FX_R13.07** (Bör): a tournament for up to eight local players, all against all, 3 points for a win and 1 for a draw.
- **FX_R12.09** (Bör): computer opponents in the multiplayer modes have names and a personality (aggression, caution) and remember who last shot them down.

Part A (classes and weapons, `0080`) is the base. Part B (the team modes, level format 8, team bots in `ai/internal/TeamTasks.java`) is built at the same time on its own branch. So this part keeps away from the setup's mode rows, the level format and the duel bot's decisions: personality is data the bot reads and a thin layer around its choices.

## Decisions

### The ranking list (FX_R13.11)

**The rule is an Elo rating,** not points per win:
- Points per win rewards playing many matches, not playing well, and a win over the best counts as much as one over the newest. An Elo rating moves by how surprising a result is, so a list of a few local players settles where they really stand, and no one climbs by playing more.
- Every profile starts at **1000** (`startRating`).
- After a match, **each pair of profiles on different sides** is one game. The one on the winning side won it; when no side won, or a third side did (a bot, or a team of no profile), the two drew.
- What one gains the other loses: `round(32 × (S − E))`, where `S` is 1, ½ or 0, `E = 1 / (1 + 10^((other − own) / 400))`, the step 32 (`ratingStep`) and the spread 400 (`ratingSpread`). All pairs are worked out from the ratings before the match, then added. Rounded per pair, with `StrictMath`, so the ratings add up to the same sum whatever is played, and the same matches give the same list on every machine (`RankingTest`).
- Teammates are not rated against each other. A profile with no other profile on another side played no ranked match: **a match against bots alone is not ranked**, nor a guest's. The list is between profiles.
- Each entry also counts its ranked matches, won, drawn and lost: the match as a whole, by whether its side won.
- Two new profiles, a win: 1016 and 984. The lower then beating the higher gains 17 (1001 and 999). A draw between 1016 and 984 gives the lower 1.

**Where it is kept:** a file of its own, `ranglista.json`, beside `profiler.json` in the player's files, format `RankingDef` version 1, entries by the profile's name. Not in the profiles' format as its version 2:
- the profiles' file would need a migration and a sample, and every profile would carry a rating it has before playing anyone;
- a broken ranking file costs the ranking, not the profiles;
- the progress in missions (`0070`) set the pattern: a file of its own, keyed by the profile's name.

A file that cannot be read, or of a newer version, is set aside as the other stores do (`.trasig`), the game starts with no one ranked, and the main menu says so (`notice.ranking`). A profile renamed keeps its entry; one deleted leaves the list.

**Shown:** the profiles' list has a row "Ranglista" after "Ny profil", leading to the ranking's page: the rule in a line, then each profile best first, with its place (shared by equal ratings), rating, matches, won, drawn and lost, in columns as the results are. Each profile's page has a line "Ranglista: plats 2 av 5   Betyg 984", or "inte rankad än". The ranking is updated after every match that ends; a match left from the pause is no match.

The rule's numbers are in `data/standings.json` (`StandingsDef`), with the tournament's points, as tuning values are.

### The tournament (FX_R13.07)

- **Set up** from the main menu's new row "Turnering": the level (the duel's, own levels too), the rule set, the bots' level, and eight entrant rows. An entrant row cycles: no one, a guest, each profile no other row has, each named bot no other row has. At least two are needed.
- **The order** of the matches is the circle method, round by round: each entrant meets each other once, and no one plays twice in a round; with an odd number one sits out each round. Eight entrants make 28 matches. The order follows from the number of entrants, so the file needs only the matches played.
- **A match** is a duel of one match on the tournament's level and rules, the two entrants in the first two seats, each in the fighter with its afterburner and full bombs, with the rule set's lives. **Keys:** the first-named flies with the keys of the settings' player 1, the other with player 2's, guest or profile alike. A profile's own keys are not used: profiles made with the defaults all have player 1's keys, and eight profiles cannot all have keys apart on one keyboard. The table says so.
- **The table** is shown before the first match, between matches and at the end: each entrant's place, played, won, drawn, lost and points, 3 for a win and 1 for a draw (`data/standings.json`); ordered by points, then wins, then the order they were entered; equal points and wins share a place. Under it the next match ("Match 2 av 3: Ada (bot) mot Anna"), or at the end who won ("Turneringen är slut. Ada (bot) vann.", or a shared first place).
- **The results** of a tournament's match have one row, "Till turneringen". A profile that plays adds the match to its statistics, and **two profiles that meet are ranked**, as in any match.
- **Interrupted, it is resumed.** The tournament is saved in `turnering.json` (`TournamentDef` version 1) when it starts and after every match. Leaving its table for the menu ("Till menyn, turneringen sparas"), or closing the game, keeps it; "Turnering" in the main menu then opens its table where it stood. A match left from the pause is not counted and is next again. Resuming was chosen over abandoning because a tournament of eight is 28 matches, more than an evening.
- **It ends** by "Avsluta turneringen" once played out, or "Avbryt turneringen" before: either way the file is removed, through a new `HomeFiles.delete`, and the next "Turnering" sets up a new one.
- A file that cannot be read, of a newer version, whose matches do not follow the order, or that names a level, rule set, bots' level or named bot the game no longer has, is set aside and the menu says so (`notice.tournament`). A profile renamed is renamed in the tournament; one deleted plays on as a guest under its old name.

### The bots' names and personality (FX_R12.09)

**The data:** `data/personalities.json`, format `PersonalitiesDef` version 1, a file of its own rather than `bots.json` version 3: part B may change the bots' data at the same time, a personality is a character and not how bots fly, and a new file needs no migration. It holds:
- **eight named bots,** each with an aggression and a caution from 0 to 1, ½ neutral: Ada (0.9, 0.2), Bruno (0.6, 0.6), Cleo (0.3, 0.9), Dag (0.5, 0.5), Esme (0.2, 0.4), Frej (1, 0.3), Gry (0.6, 0.8), Holger (0.4, 0.2);
- **the effects:** each names a trait and a number of the bots' data (a field of `BotsDef.Behaviour` or `BotsDef.Level`) and a factor. The number is multiplied by `factor^(2 × trait − 1)`: the factor at 1, its inverse at 0, exactly 1 at ½. Aggression raises `eagerness` (1.6) and `approachSpeed` (1.5) and lowers `closeIn` (0.4) and `dodgeBelow` (0.4): it fires from farther, closes in faster and nearer, and lets its shield take more. Caution raises `closeIn` (1.5), `margin` (1.6), `dodgeBelow` (1.6), `repairBelow` and `refuelBelow` (1.5) and lowers `approachSpeed` (0.6);
- **`keepAway`** (0.7): a bot of caution above ½ that attacks turns away and flies off, without firing, from a target nearer than `keepAway × (2 × caution − 1)` of its own firing range, and turns back at its next thought. A share of the range, so that a cautious easy bot still has room to fire.

**In the bot:** `Bots.rival(...)` makes a `Rival`, a named duel bot with all its kit (`0080`):
- `ai/internal/Personalities` (new) copies the `Behaviour` and the `Level` with each number multiplied by its factor, by the records' components, so a field part B adds to them is carried over unchanged. A neutral personality gives back equal records.
- `ai/internal/RivalBot` (new) wraps the duel bot: it hears the match's events (`Rival` is an `EventSink`; the game registers it with `Match.addEventListener`), remembers the ship that last shot it down (`shotDownBy`), and applies the keep-away to the duel bot's controls.
- **`DuelBot`** got a field `grudge` with `grudge()` and `grudge(int)`, a getter `target()`, `range()` made package-visible, and one changed line in `think`: `target = grudged(view, slot, nearestEnemy(...))`, where the new `grudged` gives the grudge's slot when that ship is in play and of another team, and otherwise the nearest. With no grudge, which only a `RivalBot` sets, it is the line it was. Nothing else of `DuelBot` changed.
- **The memory:** shot down by another ship, the bot attacks that one rather than the nearest whenever it is in play, until it shoots it down in return; it still remembers it after (`shotDownBy`), until another shoots it down. Shot down by itself, a wall or a body, it remembers no one. The memory lasts the match.

**Unchanged:** `Bots.duel` (both) is neutral and untouched, so the soak, the ladder, `ClassBalanceTest` and `MatchDeterminismTest`, which fly it, play as before. A neutral rival flies step for step as `Bots.duel` with all its kit (`PersonalityTest`).

**In the game:** every bot that fills a seat is the named bot of its seat, in the data's order: seat 1 Ada, seat 2 Bruno, seat 3 Cleo, seat 4 Dag; a tournament's bot is the one entered. A fighting seat flies `Bots.rival` with that personality (duel and the waves; a race's bot is the racing bot, named but without personality). The name is shown:
- in the setup's seat row, "bot Bruno, lätt" in place of "bot, lätt", and "bot Bruno" in a race;
- in the display, "Bruno (bot)" in place of "Spelare 2 (bot)";
- in the results: each row, the title "Bruno (bot) vann", and a race's "Ada (bot) vann loppet på …". A profile is now named in the results too ("Anna vann"); a guest is still "Spelare 1".

The game checks at start that the data names a bot for each of the four seats. A recording's setup line is unchanged: it names a bot's level, not its name; the bots' controls are recorded, so a recording plays back without the bots, as before (`0063`).

### Measured

`PersonalityTest`, slow (`slowTest`, 3 s): duels on the five duel levels with seeds 1 and 2, both bots medium, 40 s at most, the first second on seeded random controls as in the soak. Cautious is aggression ½, caution 1; aggressive is aggression 1, caution ½. Close quarters: nearer than 400 e, as a share of the steps both are in play.

| Duel | Duels | At close quarters | Distance at slot 0's shots (e) | Slot 0's shots a duel |
|---|---|---|---|---|
| neutral against neutral | 10 | 16.5 % | 460 | 45.0 |
| cautious against neutral | 10 | 16.7 % | 591 | 16.1 |
| cautious against cautious | 10 | 5.6 % | 640 | 16.0 |
| aggressive against neutral | 10 | 29.6 % | 472 | 72.7 |

The test holds a cautious bot to firing from more than 1.1 times the neutral one's distance against a neutral bot, and two cautious bots to less than 0.6 of two neutral ones' time at close quarters; an aggressive bot to more than 1.3 times the neutral one's shots and more time at close quarters. Against a neutral bot that chases it, a cautious one is not at close quarters less often: it turns away, the other follows. Report: `ai/build/bots/personalities.md`.

## Consequences

- **Planted faults** (each caught, then put back):
  - in the ranking, at once: the rule leaving out what the ratings expect (every game moves by half the step); the game giving no profile to rate after a match; a broken list read as empty without being set aside. `RankingTest` failed three of its five tests and `TournamentGameTest` the two that rank.
  - in the tournament, at once: the order leaving out its last round; a draw giving a win's points; a match played not saved. `TournamentTest` failed three of its four tests and `TournamentGameTest` two of four. The draw's points alone: `TournamentTest`'s table test failed.
  - in the game's bots, at once: the match not telling its bots its events, and the setup naming no bot. `RivalsInTheGameTest` and `TournamentGameTest.aBotIsNamedInTheSetupAndTheResults` failed.
  - in the bots, at once: the bot forgetting who shot it down, the traits changing nothing, and a cautious bot keeping no distance. `PersonalityTest` failed all three of its tests, the seeded duels among them, and `RivalsInTheGameTest` failed. The keep-away alone: the seeded duels failed, a cautious bot firing from 452 e against the neutral one's 460, and two cautious bots at close quarters 18.9 % of the time against two neutral ones' 16.5 %. Caution's changes to the bots' numbers do not by themselves keep a bot away; turning away does.
- **The soak**, run on this branch after the change to `DuelBot` (`./gradlew soak`, 8 min 22 s), gave W7's and part A's headline again: 1 000 matches, 17 034 797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems. It flies `Bots.duel`, whose grudge is never set. `MatchDeterminismTest` passes unchanged. `ai`'s `slowTest` (2 min 19 s) gave the ladder's numbers of `0063` and `0080` again (medium beat easy 38 of 40, hard beat medium 36, hard beat easy 40) and `ClassBalanceTest`'s table of `0080` match for match.
- **Statuses:** done: FX_R13.11 (`RankingTest`, `TournamentGameTest`), FX_R13.07 (`TournamentTest`, `TournamentGameTest`, `StandingsFormatTest`), FX_R12.09 (`PersonalityTest`, its seeded duels in `slowTest`, `RivalsInTheGameTest`, `TournamentGameTest`).
- **Format changes:** four new formats, each version 1, so no migration and no old-version sample: `RankingDef` (`ranglista.json`), `StandingsDef` (`data/standings.json`), `PersonalitiesDef` (`data/personalities.json`), `TournamentDef` (`turnering.json`); samples of the player's two in `format/src/test/resources/ranking/v1` and `tournament/v1`, and all four in the null sweep (`NullsTest`). Checks in `format/internal/StandingsChecks`. `HomeFiles` gets `delete`; `HomeDirectory` removes the file, a missing one being no failure.
- **The main menu has a seventh row,** "Turnering", after "Spela": the approved `game-menu.png` differs from its reference in 2 594 pixels, the rows from "Turnering" down (`./gradlew :client-gdx:renderTest`). It must be approved anew (`bildgranskare`, a `golden` commit); this part does not change it. The profiles' list has a row more; it has no reference image. Every other reference image is byte for byte what the probe draws, `game-setup.png` among them: its seats are people and no one, so no bot's name shows. `lab-screen.png` differs too (120 pixels, the tuning panel's "(90 till nedanför)"), as on part A's base; that is part A's (`0080`), not this part's.
- **Existing tests** that named bots "bot, lätt", "Spelare 2 bot" or "Spelare 2 vann" now name Bruno, and those that counted the main menu's rows count seven. The texts `setup.botEasy`, `setup.botMedium` and `setup.botHard` are gone; `setup.bot`, `hud.playerBot` and `results.bot` stay for a bot without a name, which only a test builds.
- **The game's bots fly with personality** where they flew neutral: Bruno, the seat-2 bot a person meets first, is steady (0.6, 0.6). How hard each level is against a person may shift; the ladder measures `Bots.duel` and does not show it.
- **Probe images** (`RenderProbe`, written to `client-gdx/build/render`, not installed as references): `game-ranking.png`, the ranking's page with four profiles, two of them sharing a place; `game-tournament.png`, the table of a tournament of five (a profile, two guests, Ada and Frej) after four of its ten matches, one a draw.

### Not built, and why

- **Rating against bots:** matches against bots are not ranked; a player alone has no rank. Bots of fixed ratings per level would rank them; that is the customer's choice (below).
- **A class per entrant in a tournament:** every tournament match is flown in the fighter with its afterburner, so that the setup is one screen. The duel's setup offers every class.
- **Choosing a bot's personality in the setup:** a seat's bot is the named bot of its seat; choosing would add a row per seat, and the setup's picture would move.
- **A memory across matches:** a bot remembers who shot it down for the match; a series or tournament starts each match fresh.
- **The team modes:** part B's. A team match is ranked by the same rule (pairs on different teams, by the winning team), but part B's modes are not on this branch and no test plays one.

### Questions for the customer

1. **The ranking's rule:** Elo, start 1000, step 32. Should matches against bots count, with each level a fixed rating (say easy 800, medium 1000, hard 1200)?
2. **A match of three or four** where a bot or a third player wins: the profiles that lost are counted as having drawn with each other. Or should the one who lasted longer win?
3. **Keys in a tournament** are the settings' players 1 and 2, not the profiles'. Is that right for how you play?
4. **The tournament is one level and one rule set.** Should each round go to the next level?
5. **The named bots,** their names and traits, and the seat order (Ada, Bruno, Cleo, Dag): should a player choose which bot sits where?
6. **A grudge lasts until avenged.** Should it last the whole match, or carry over through a series or tournament?

### What only a person can judge

Whether the bots feel like characters; whether a cautious bot that turns away is fun or only annoying; whether the ranking's numbers mean something to players; whether a tournament of eight on one keyboard works in practice. That is the wave's human check.

## Addendum, 2026-12-09: merged with parts A and B

This part was merged onto parts A and B (`0083`); `0085` records how. What it changes here:

- **The grudge in a team mode.** `think` takes the grudge, then a team mode's priority target (a ship that carries the bot's flag, pulls the ball or carries crystals), which wins. A grudge chooses among the other team's ships when no one carries anything.
- **The team modes are built.** Every bot of a team mode, of a seat or of a free place, is a named rival with all its class carries. The free places take the names no seat's bot has, in the data's order, then the list again with a number ("Ada 2"), with the personality of the name they bear.
- **A team match is ranked** by the rule above, its teams the sides; a test plays one (`TournamentGameTest`).
