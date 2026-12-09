# 0083 W8's parts A and B merged

**Status:** in force, with an addendum after part D was merged (2026-12-09, `0085`). 2026-12-09. Wave W8: part A (`0080`, the ship classes, weapons and abilities) and part B (`0081`, the team modes) merged into one. Changes `format.api` (tuning format 8 is one version of seven names) and the recording's setup line; fills FX_R13.10. Written in English at the customer's request.

## Context

W8's parts A and B were built side by side from W7's gate (`ee4ac97`): part A on branch `w8` to `d057491`, part B on its own branch to `c9757d0`. Each added names to tuning format 8, a field to a slot of a recording's setup line and rows to the setup, and each left a seam for the other: part A kept its tuning names together so that part B's could join them, and left FX_R13.10 in progress until the team modes were in; part B touched the duel bot in four places only, so that part A's bot could take them. This note records how the two were joined (merge commit `8d6eec5`), what was decided where they met, and what was measured after.

## Decisions

### Where the parts met, and how each was resolved

Of the 32 files both parts changed, git merged 16 by itself where the parts touched different lines: `tuning.json` (part A's five names after `feat.curveDegrees`, part B's two last), both text files (no key twice), `GameFlow`, `GameView`, `TextWalkTest`, `RenderProbe`, `World`, `Ships`, `Waves`, `Formats`, `FormatsTest`, `material.md`, `krav.yaml`, `kravspecifikation.md`, and the version 7 tuning sample, which both had added alike. It stopped at 16:

| File | The conflict | Resolved |
|---|---|---|
| `FormatVersion` | Each part's comment on `TUNING = 8` | One version, the values of both parts (`0080`, `0081`, this note) |
| `TuningV7ToV8` | Added by both, each with its own names | One migration of seven names, part A's five then part B's two (below) |
| `Tuning` | `NAMES` ended with each part's names; `problem` named `shieldPulse.reach` or `collect.carry` as a value that must be above zero | `NAMES` holds part A's five then part B's two, and `TEAM_NAMES` is kept; both values must be above zero. `get` and `set` merged by themselves |
| `SimEvent` | Each part added events to the sealed list and records at the end | Both: `Beamed`, `Jumped`, `ShieldPulsed`, then `ObjectTaken`, `ObjectDropped`, `FlagReturned`, `Scored` |
| `TestWorlds`, `Fixtures`, `ClientFixtures` | Each part's tuning values, and imports | Both parts' seven values; the imports of both |
| `SimApiContractTest` | 74 names (A) and 71 (B) | 76: W7's 69 and seven |
| `DuelBot` | `decide`: part A's missile and ability presses, part B's tether press | Both, in that order. The rest of part B's four places (`think`'s priority target, `task`'s `default ->` case, the `flier` field, the import) merged by themselves |
| `DuelRecording` | Both parts made the fifth field of a slot their own: the class (A) and the team (B) | The class stays fifth; a team mode's slot names its team sixth (below) |
| `DuelSetup` | The arrays of four (A's `bombs`, `ships`) against part B's places (`PLACES`, 20); part A's class row against part B's empty lives row in a team mode; part B's `int ships`, the number of ships in a team match, against part A's `int[] ships`, each place's class | Every array of places is 20 long; the class row is offered in a team mode as in every other mode with players' choices, under part B's empty lives row; part B's number is renamed `shipCount` |
| `GameData` | `checkPlayable`: part A judges a shipped level with every class, part B a team mode's in two teams under a time limit | Both: every shipped level, the five team levels too, is judged with four ships of every class, in a team mode in two teams with the time limit |
| `GameMatch` | The pilot's class (A) against its team (B) | Each place flies its class on its team; every bot, of a seat or of a free place, flies part A's `Bots.duel` with all its class carries |
| `granssnitt.md`, `moduler.md` | Each part's rows | Both, with the format versions now level 8, tuning 8, ship 4, weapon 4 |
| `matris.md` | Generated | Generated again (`kravGenerate`) |

One meeting git did not see: a bot in a team mode's free place is a slot after the seats, and `GameScene` drew every slot after the players' in the outline of a computer ship's class, or player 1's when it has none. With classes, a free place's bot would have been drawn in player 1's class. `GameView.shapes` now gives the outline of every slot whose class the match knows, the free places' too, and `GameScene` takes a slot's own outline before a computer ship's.

### Tuning format 8: one version, seven names

`TuningV7ToV8` gives a version 7 file:

| Name | Value | Part | In the state sum |
|---|---|---|---|
| `jump.distance` | 120 | A (`0080`) | always |
| `jump.charge` | 6 | A | always |
| `shieldPulse.impulsePerShield` | 15 | A | always |
| `shieldPulse.reach` | 160 | A | always |
| `shieldPulse.damagePerImpulse` | 0.012 | A | always |
| `mode.reach` | 4 | B (`0081`) | only in a team mode (`Tuning.TEAM_NAMES`) |
| `collect.carry` | 3 | B | only in a team mode |

One version 7 sample, `format/src/test/resources/data/v7/tuning.json`: both parts had added the same file, byte for byte. `ShipsAndWeaponsFormatTest` (part A's five) and `TeamFormatTest` (part B's two) read it. The shipped `tuning.json` holds 116 names; the simulation names 76 of them (`Simulations.tuningNames`).

### The recording's setup line

A slot of a match's setup line is `lives:equipment:rounds:who:class`, and in a team mode `:team` after the class:

```
flag/3/120 levels/dubbelstjarnan.json data/rules/modern.json 3:AFTERBURNER:0,6:person:scout:0 3:AFTERBURNER:0,4:person:defender:1 3:AFTERBURNER:0,4:medium:fighter:0 3:AFTERBURNER:0,4:medium:fighter:1
```

The mode's word of a team mode is part B's, the mode, its limit of points and its length in seconds. The reading takes a fifth field as the class and, in a team mode, a sixth as the team; a slot without a class is the fighter, and one without a team is on its own (in Vågor, team 0), so a line of W7's form is read as it was. Part B's own form, with the team fifth, was never in a build beyond its branch and is not read. As at every change of the data, a recording made with W7's data is refused by its data checksum before its line is read.

### FX_R13.10: every class in every mode with players' choices

"I flerspelarlägen ska alla skepp och vapen vara tillgängliga från början." Part A offered every class with each piece of equipment in the duel, the races and the waves, and showed that the four classes carry every weapon but the shrapnel; it left the requirement in progress until the team modes were in. Merged, the setup's row "skepp och utrustning" is offered in each of the five team modes as in the others, cycling the twenty choices, and nothing locks one: no profile, progress or rank.

**The bots of the free places fly the fighter** with its afterburner and a full magazine, the first choice of the row, as a seat starts. Decided so because the free places have no rows in the setup to choose by, part B's balance was measured with fighters, and a team mode with free places then plays as part B measured it whatever the seats choose. A seat that is a bot flies the class chosen for it.

Shown by `TeamClassesGameTest`: in a game with no profile, every mode but Uppdrag (Duell, Lopp, Lopp först i mål, Vågor, Strid, Erövra flaggan, Samlarkamp, Boll, Håll zonen) offers the same twenty choices and comes round; a flag match of a scout and a defender chosen in the seats and two bots in the free places starts each slot in its class (by its radius) and team, the bots in the fighter, is recorded with each slot's class and team, and plays back to the same end; and a duel's line written as W7 wrote it, without classes, plays back to the same end as the fighters it was; and in a Strid of a scout against a free place's bot, the bot is drawn in the fighter's outline, not in player 1's class. With part A's `ClassesGameTest` (every weapon carried by a class, each class flown with its own weapons and display) the whole requirement is shown, and FX_R13.10 is set to done.

**The team bots with the classes' kit** (`TeamKitTest`): in a Strid of eight bots, two of each class, each fires only what its class carries, the scout its spreader and missile, the fighter its cannon, the bomber its rocket, the defender its laser, and they score; in an Erövra flaggan of a scout and a bomber against a defender and a fighter, both teams take the other's flag. The bot's triggers (`mayFire`, the bomb, the missile, the mine, the equipment) are decided on whatever target its team task gave it, so a team bot uses its kit as a duel bot does.

### The reference sums

No reference sum moved at the merge: the merged code gives part A's three values. Shown by leaving the new state out of the sum: with all seven names of tuning 8 left out of `World.stateHash` (a change made for the check and put back), the three tests reported W7's values, the ones part A showed:

| Sum | W7 (all seven names left out) | Part A, and merged |
|---|---|---|
| `DeterminismTest` | `0xe647ccfbd394ee05` | `0xf4e9a937045e0a77` |
| `MatchDeterminismTest` | `0x9623fde489aaff52` | `0x67babce9189b0f90` |
| `flight.replay` | `d1114fd9596a463d` | `65d12372cebf7c6f` |

Part B's two names are summed only in a team mode, and none of the three is one, so they add nothing; part B's other state (`TeamPlay.hash`, `Ships.modeMass`) adds nothing outside a team mode. No reference sum of a team match is recorded.

### The balance after the merge

`./gradlew :ai:slowTest` (13 min 4 s; its four test classes pass) gave both parts' tables again, number for number.

`ClassBalanceTest` (23 s), as `0080`:

| A | B | Matches | A won | B won | Drawn | A's share |
|---|---|---|---|---|---|---|
| Scout | Fighter | 40 | 15 | 19 | 6 | 45.0 % |
| Scout | Bomber | 40 | 16 | 19 | 5 | 46.3 % |
| Scout | Defender | 40 | 17 | 20 | 3 | 46.3 % |
| Fighter | Bomber | 40 | 14 | 18 | 8 | 45.0 % |
| Fighter | Defender | 40 | 22 | 14 | 4 | 60.0 % |
| Bomber | Defender | 40 | 18 | 17 | 5 | 51.2 % |

`TeamBalanceTest` (639 s), as `0081`: every one of the fifteen rows the same, team 0's share between 48.4 % (Brunnarna, ball) and 54.0 % (Fyrklövern, battle). `BotLadderTest` gave `0063`'s ladder again (medium beat easy 38 of 40, hard beat medium 36, hard beat easy 40), and `EnemyLadderTest` passed.

**What the team balance measures:** medium bots in the fighter with the cannon-only `Bots.duel`, as part B built it. The game's team bots fly part A's `Bots.duel` with all their class carries, and the free places' in the fighter with its afterburner and bombs: the table is not a measure of that bot, nor of mixed classes. The levels are mirrored, so a fair share is expected; it is not measured here.

### Measured after the merge

- **The soak** (`./gradlew soak`, 8 min 43 s): 1 000 matches, 17 034 797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems: W7's headline. It flies the old `Bots.duel` and the fighter, as `0080` chose.
- **The flight lab** (`./gradlew labb`): 68 of 68 requirements met (part B's 65 and part A's three of `vapen-w8`), 6 of 6 guide values within tolerance.
- **The images** (`./gradlew :client-gdx:renderTest`, after `renderProbe`): 49 tests, 5 failed, each an approved image that moved, as both parts said; every other reference matches, `game-setup.png` too. No reference is changed here; the moved ones are for `bildgranskare` to judge:
  - `lab-screen.png`, 127 pixels: the tuning panel's last line reads "(92 till nedanför)" where the reference reads "(85 till nedanför)": tuning 8's seven names are seven rows more.
  - `editor.png` (8 252 pixels), `editor-mission.png` (8 381), `editor-campaign.png` (8 417), `editor-campaign-long.png` (8 417): the toolbar's second and third rows, which hold part B's five tools (Flagga, Boll, Kristall, Bas, Håll-zon) and wrap the rest one place on.
  - New probe images, not references: `game-classes.png` (part A) and `game-battle.png`, `game-flag.png`, `game-collect.png`, `game-ball.png`, `game-hold.png` (part B), written to `client-gdx/build/render`.
- **`quick`:** 2 min 4 s on this machine with every test run again (`cleanTest quick`, nothing to compile), over its 90 s; the commit hooks of this merge took 1 min 47 s to 2 min. Not changed here.

## Consequences

- **Planted faults** (each caught, then put back): the class row empty in a team mode (`TeamClassesGameTest`: the mode walk and the recorded match failed); the team not read back from a recording (the playback refused the match: "played by two teams, 0 and 1"); a free place's bot drawn in player 1's outline, as before the fix (the outline test failed: the scout's sides, not the fighter's); the secondary and ability buttons dropped in a team mode (`TeamKitTest`: the scout fired no missile). Four of four caught.
- **The reviews** (`docs/waves/W8/kravrevision-merge.md`, `arkitektur-merge.md`), asked for at this merge. Taken in: this note (both found it missing), the addenda to `0080` and `0081`, `MatchSetup`'s contract on where a ship of a team starts, `granssnitt.md`'s three rows of three cells, `moduler.md`'s lab row (fourteen scenes), the team read from a recording only in a team mode, and `TeamKitTest`'s flag test, which now checks that a flag is taken by the other team. Left open, for the wave:
  - The class flown is shown in the duel and in Erövra flaggan; the other modes rely on the one line in `GameMatch` that gives every place its class.
  - The team balance with the game's own bot and with mixed classes (above).
  - A player's own level that a class cannot play shows `setup.cannotStart` (`0080`), untested.
  - Where the parts meet in play and no test looks: a jump while the tether holds the ball, and the laser stopped by a flag or crystal at home. No test uses the jump or the shield pulse in a team mode.
  - Part B's rules restated in the setup (the team modes' numbers of ships and their two-team modes, against `LevelRules`), `GameMatch.timed` copying a rule set field by field, `DuelRecording.DATA` against `GameData`'s lists, and `collect.carry` taking a fraction.
- **Statuses:** FX_R13.10 is done. Nothing else changed status at the merge.
- **The setup:** a team mode's seats show the class row under an empty lives row; part B's number of ships is `shipCount` in `DuelSetup`.

### What only a person can judge

Whether a scout, a bomber or a defender is worth choosing in each team mode, beside the fighters of the free places; whether the free places should fly a class of their own or a mix; whether the classes keep the team modes fair when the seats choose differently.

## Addendum, 2026-12-09: part D merged

Part D (`0082`) was merged onto this merge; `0085` records how. What it changes here: every bot of a seat or of a free place flies part A's duel bot with all its class carries as before, now made by `Bots.rival` as a named bot with a personality and a memory of who shot it down; with a neutral personality it flies as `Bots.duel` does. The free places' bots still fly the fighter with its afterburner.
