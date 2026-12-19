# 0119 W9b part H: bots that sling and curve their shots

**Status:** in force. 2026-12-18, wave W9b, part H (`0111`). Written in English at the customer's request. Changes the bots' data format (version 5: ten values in `BotsDef.Behaviour`, the flag `BotsDef.Level.slings`, the aim `BotsDef.AIM_CURVED`) and what `ai.api`'s `Bots.duel` and `Bots.rival` make of it; no signature of `ai.api` changes. `0118` is part G's. The customer answered questions 1, 3 and 5 on 2026-12-19 (`0121`; addendum last).

## Context

FX_R12.05 (Kan, Förslag): "På högsta svårighetsgrad ska datorstyrda skepp kunna använda slungor och krökta skott." The plan's proof: "på högsta nivån slungar sig boten runt en kropp och träffar med krökta skott i en uppmätt serie botmatcher, med frö; lägre nivåer gör det inte" (`docs/genomforandeplan.md`, W9b).

Until now the hard level's aim followed the shot's and the target's predicted paths (`AIM_PATH`, `0063`), but nothing in the bot chose a way round a body, and a shot that the path aim sent into a planet was fired anyway. The requirement does not say:
- which computer ships: the duel's bots, the named opponents, or also the computer's ships in Vågor and the missions;
- what a sling is to the bot: the simulation knows two, the sling bonus (FX_R04.14) and the aerobatics `SLING` (a quarter turn in a body's near zone, FX_R13.05);
- what a curved shot is: the aerobatics `CURVED_SHOT` counts a hit with a shot gravity turned by 30° or more (FX_R13.05);
- what "lower levels do not" means, when any ship may fly a sling or bend a shot by chance.

Each choice below is the builder's (`0111`), for the customer to change.

## What the bots did by chance before

Measured on the code before this part (the parent `80285cde`), in the series below (`BotTricksSeriesTest`'s duels, without its counts of what the bot chose): each level against itself on Tvillingarna and Månringen under the modern rules, the game's named opponents in turn, 32 duels a level and map (16 seeds from each start place), 64 ships.

| Level | Map | Sling stunts | Sling bonuses | Curved hits (≥ 30°) | Hits | Duels with a crash |
|---|---|---|---|---|---|---|
| easy | Tvillingarna | 111 | 145 | 0 | 2 167 | 0 of 32 |
| medium | Tvillingarna | 88 | 158 | 1 | 2 312 | 0 of 32 |
| hard | Tvillingarna | 72 | 137 | 2 | 1 814 | 0 of 32 |
| easy | Månringen | 65 | 88 | 1 | 2 093 | 0 of 32 |
| medium | Månringen | 80 | 140 | 2 | 2 139 | 2 of 32 |
| hard | Månringen | 80 | 123 | 3 | 1 643 | 1 of 32 |

Every level slings past a planet by chance: a pass through a near zone at half the escape speed, which a ship falling toward a planet has, earns the bonus. So "lower levels do not" cannot mean that a lower level is never given a sling; it means that a lower level never chooses one, and never searches for a bent shot. Hits with a shot turned by 30° are rare at every level: a shot at the cannon's 600 e/s that grazes a body's surface is turned by at most 2·asin(1 / (1 + v²/(gR))), a hyperbolic pass with the pull falling as the square of the distance: 11° by Tvillingarna's planets (gR = 38 400 e²/s²) and 16° by Månringen's (60 000). A 30° turn takes gR of about 126 000, or a shot that leaves slower than the cannon's speed, fired against the ship's own motion. The few such hits above are likely of that kind; that was not checked.

## Decision

**Only the duel's bots, at the level whose data says so.** `Orders` gains `tricks`: true for the duel bot (`Bots.duel`, both kinds) and the named opponent (`Bots.rival`), false for a ship the computer flies (`Bots.computer`). A computer ship of the level `hard` aims by the path as before and never slings (question 1).

**The curved aim is also used in the team modes.** The sling is kept out of them (below), but the curved aim is not: `DuelBot.curving` asks only `tricks`, the gun and the level's aim. A team mode's bots are named opponents (`Bots.rival`), so a `hard` bot there bends its shots, and holds its fire when it finds none. The W9b gate's flight-lab review measured it on Moderskeppen with four bots, 4 × 180 s: 64 to 270 searches and 6 to 70 aims found per match, no `hard` bot dead of a body or a wall, `medium` with none. No series asserts it: `TeamBalanceTest` plays `medium` bots. (Added at the W9b gate, 2026-12-18, from the gate's flight-lab review, N1.)

**The data says which levels do it.** Bots' format 5:
- `Level.slings`: whether a duel bot of the level slings; shipped true only for `hard`.
- the aim `curved` (`BotsDef.AIM_CURVED`): the path aim, and the search below when a body is in the shot's way; shipped only for `hard`, whose aim was `path`.
- ten `Behaviour` values, below.

`BotsV4ToV5` gives a file of version 4 the shipped values, `slings` false on every level, and each level its own aim: a version 4 file flies exactly as it flew. It refuses a version 4 file that names a field of version 5, or the aim `curved`. The format 4 constructors of `Behaviour` and `Level` do the same. `DataChecks.bots` names a value out of its range.

| Value | Shipped | Range | Meaning |
|---|---|---|---|
| `slingPass` | 2.0 | above 1, below 3 | the pass it aims for, at most this many of the body's radii from its centre |
| `slingEntry` | 0.6 | positive | the speed it comes at the body with, as a share of the escape speed from the surface, at least the cruise speed. At 0.6 it has no effect on the shipped duel levels: 0.6 of their escape speed, with the range's fade, is 154 e/s on Tvillingarna and 192 e/s on Månringen, below the cruise speed of 220 e/s. It acts above about 0.86 and 0.69 |
| `slingLook` | 4 | positive, at most 10 s | how far ahead it follows its coasting path to see whether the pass will come |
| `slingGiveUp` | 15 | positive | seconds before a sling is given up, counted from its start and again from the near zone |
| `slingRest` | 10 | positive | seconds after a sling before the next |
| `curveSpan` | 1.3 | positive, below π | how far either side of the straight line it searches, in radians |
| `curveHeadings` | 24 | whole, 2 to 64 | headings tried first |
| `curveNarrow` | 6 | whole, 0 to 16 | times it halves the spacing round the best and tries either side |
| `curveMiss` | 4 | positive | a shot whose path passes the target's this near is one to fire, in e |
| `curveAimed` | 0.02 | positive, below π | how near the nose must be to such a heading to fire, in radians |

**The sling.** A new `Doing.SLING`, below refuelling and repairing and above the task or attack. A duel bot whose level slings, hunting outside the team modes, and not saving its fuel, begins a sling when:
- its target is farther than it closes in to (`closeIn` of its range);
- the straight line to the target crosses the near zone (three radii) of a body that stands still, the bot itself outside that zone;
- the body pulls no harder, at a pass its margin above the surface, than the bot's engine pushes: a ship that came too low there could climb away. No sling round Skuggsidan's kind of planet;
- the body is nearer to the bot than to its target, by more than the bot's margin: a sling takes it past the body toward a target beyond. A target as near the body could as well come round it, and two bots that both slung round it would go round it the same way and chase each other on its opposite sides, out of each other's reach. Before this rule, two `hard` bots that start facing each other across Månringen's planet did that for the whole of a 120 s match;
- it has flown no sling within `slingRest`.

It goes round on the side the line passes the body (the shorter way), for a pass between its margin above the surface and `slingPass` radii from the centre. Each time it thinks it predicts its coasting path `slingLook` ahead (one path):
- while that path makes the pass in the planned sense, and once it is in the near zone, it coasts with its nose on its aim, firing as it goes;
- otherwise it pushes toward the point of the pass, square to the line from the ship to the body, at the cruise speed or `slingEntry` of the escape speed, whichever is more, and no slower than it already goes that way; it makes up only the part of the pull that would take it off that line.

The sling ends when the ship has been in the near zone and is out again; before it is in, when its target comes within the distance it closes in to; and after `slingGiveUp`. Keeping out of a crash and dodging fire come first throughout.

**The curved aim.** A level that aims `curved` first aims by the path, as `hard` did. It then follows the shot fired along that aim and the target's path over the shot's life (two paths). When that shot passes the target farther than `curveMiss` and either ends on a body or the straight line to the target crosses one, it searches (`CurvedAim`):
- `curveHeadings` headings spread over `curveSpan` either side of the straight line, one path each;
- `curveNarrow` times, the spacing halved and the heading either side of the best tried;
- the heading whose shot passes nearest the target, as far as the shot flies before it ends on a body.

If that heading passes within `curveMiss`, it is the attack aim, and the bot fires when its nose is within `curveAimed` of it, as far as its gun reaches (a shot it has followed onto the target), not only within its firing range. If none does, it fires at that target not at all, where before it fired into the planet. While it aims a bent shot it gives no gas and lights no afterburner: the shot leaves with the ship's velocity, and the window is narrow.

What the search finds depends on the map. In `BotTricksTest`'s scene, a small heavy planet with both ships just beyond its pull, every hit along a searched aim has the planet on its straight line from the muzzle, and the shots turn 26–28°. On the shipped duel levels it mostly finds a shot that passes close by a planet's rim, where the path aim's shot would have struck it, turned a few degrees; in the series below 2 of 33 such hits had a body on the straight line.

**The cost is bounded.** A decision of `hard` follows at most 7 paths without the tricks (one for keeping out of a crash, three for the path aim, three for a bomb), one for the sling, and `2 + curveHeadings + 2 × curveNarrow` for the curved aim: 46 with the shipped values, whatever the field holds. `DataChecks` caps `curveHeadings` at 64 and `curveNarrow` at 16, and no personality's trait may change either: they are among `BotsDef.WHOLE_VALUES`, with `defendEvery`, which `StandingsChecks` and `PersonalityTest` both read, so a personalities file whose effect names one is refused. `Personalities` also passes over an effect on one given otherwise (in memory), held by `PersonalityTest.anEffectOnAWholeNumberLeavesItAsTheDataHasIt`; and `BotsFormatTest.everyWholeValueIsANumberOfTheBehaviourThatTheFileMustGiveWhole` holds that each name in the list is a number of the behaviour that the file must give whole. The other direction, a whole number checked on reading but left out of the list, no test finds; that is left to review. A trait may still take another new value out of its range, `slingPass` for one; that is the general case already noted for W8.

**No random draws are added**, and `easy` and `medium` fly exactly as before: the medium duel of `MatchDeterminismTest` keeps its reference sum.

## Tests

- `BotTricksTest` (`ai`), tagged FX_R12.05, about two seconds: the game's duel bot with all its kit, against a ship that does nothing, four seeds that move the start places:
  - on a planet like Tvillingarna's between them, `hard` chooses a sling, gives gas toward its pass while it flies it, and is given the sling stunt and bonus while it flies it, in at least three seeds, and does not crash. A sling chosen but only coasted fails it;
  - on a small heavy planet between them, both ships just beyond its pull, `hard` searches, finds bent shots, and hits at least twice, in at least three seeds, with shots of its gun fired along them whose straight line from the muzzle to the hit goes through the planet: hits no straight shot could make;
  - `easy` and `medium` never choose a sling, never search, and fire no bent shot, in both scenes; their data neither slings nor aims curved;
  - no decision of `hard` follows more paths than the bound above, and one of the lower levels no more than 7;
  - two `hard` bots on Månringen under the rule set "Bara laser", which start facing each other across the planet, come within 1 000 e of each other with no body between them within 30 s (16.2 s measured, with two seeds). With the rule on the body's distance planted out, both sling round the planet and they are not within reach after 30 s; in the whole match they never were;
  - a computer ship of `hard` (`Bots.computer`, a hunting fighter), in both scenes, never chooses a sling and never searches, though the level's data slings and aims curved. With `tricks` true in `Orders.of` it fails.
- `BotTricksSeriesTest` (`ai`, slow), tagged FX_R12.05: the measured series. The game's named opponents (each in turn by the seed) in fighters with all their kit, each level against itself, on Tvillingarna and Månringen under the modern rules, from both start places with sixteen seeds each: 64 duels and 128 ships a level, up to 180 s each, in about 110 s. The report is `ai/build/bots/slungor.md`. It asserts that `hard` is given the sling stunt and the sling bonus while it flies a sling at least 75 times each over both maps (158 and 155 measured); that it hits at least 16 times with shots of its gun fired while it aims by its search (33 measured; `theHardestLevelHitsWhileItAimsByItsSearchInTheMeasuredSeries`); that `easy` and `medium` never choose a sling, never search and fire no such shot; and that `hard` dies of a planet or a wall in no larger share of its duels than `BotLadderTest` allows (`MOST_CRASHES`, 7.5 %; 0 of 64 measured). The series does not tell the hits while it aims by its search from hits the path aim would have made: with the found heading thrown away and the path aim's fired instead, the same count is 22 (the requirements audit's plant). So it shows that the bot aims by its search and still hits, not that the search wins it hits. The least numbers are about half of what was measured. With four seeds, as first written, the hits while it aims by its search were 7, and small changes anywhere in the bots moved them between 3 and 14; sixteen seeds give a count that a few hits more or less do not fail. It reports, and does not assert, the hits whose straight line from the muzzle goes through a body: 2. **The series does not yet show hits with shots bent round a body**; only `BotTricksTest`'s scene does. It counts the shots of the gun only, not bombs.
- `BotsFormatTest` (`format`), tagged FX_R18.07 and FX_R19.05: the shipped file has three levels, of which only `hard` slings and aims curved; the version 4 sample (`data/v4/bots.json`) reads with the shipped values, every level `slings` false and `hard` aiming by the path; a file of version 4 naming a field of version 5, or the aim `curved`, is refused; each new value out of its range is named. The tests of versions 1 to 3 compare their levels with the shipped levels as a version 4 file has them.

The measured series, at the end of this part:

| Level | Map | Slings chosen | Stunts / bonuses while slinging | Stunts / bonuses otherwise | Curve searches | Aims found | Shots of the gun along them | Their hits | Of them round a body | Curved hits (≥ 30°) | All hits | Duels with a crash |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| easy | Tvillingarna | 0 | 0 / 0 | 111 / 145 | 0 | 0 | 0 | 0 | 0 | 0 | 2 167 | 0 of 32 |
| medium | Tvillingarna | 0 | 0 / 0 | 88 / 158 | 0 | 0 | 0 | 0 | 0 | 1 | 2 312 | 0 of 32 |
| hard | Tvillingarna | 127 | 115 / 111 | 54 / 76 | 3 259 | 237 | 45 | 9 | 1 | 0 | 1 668 | 0 of 32 |
| easy | Månringen | 0 | 0 / 0 | 65 / 88 | 0 | 0 | 0 | 0 | 0 | 1 | 2 093 | 0 of 32 |
| medium | Månringen | 0 | 0 / 0 | 80 / 140 | 0 | 0 | 0 | 0 | 0 | 2 | 2 139 | 2 of 32 |
| hard | Månringen | 61 | 43 / 44 | 51 / 131 | 6 222 | 483 | 118 | 24 | 1 | 1 | 1 743 | 0 of 32 |

`easy` and `medium` count exactly what they counted before this part, row for row. `hard`, both maps together: sling stunts 152 → 263 (158 of them in a sling it chose), sling bonuses 260 → 362 (155 chosen), curved hits (≥ 30°) 5 → 1, hits 3 457 → 3 411. Its hits while it aims by its search come on both maps, 9 and 24.

## Other measured numbers that moved

Run on this part's code and on the parent's, on the same machine; only rows with a bot at `hard` can move, and only those did.

`BotLadderTest` (`ai/build/bots/stege.md`), `hard` against `medium`, 40 duels each; it asserts that the harder bot wins more than half, and that no level dies of a planet or a wall in more than 7.5 % of its duels. Both still hold.

| Personality | Hard won | Medium won | Drawn | On the clock | Hard crashed | Medium crashed (of all its 80 duels) |
|---|---|---|---|---|---|---|
| Cleo | 23 → 24 | 4 → 3 | 13 | 39 | 1 of 40 | 2 of 80 |
| Dag | 37 → 39 | 0 | 3 → 1 | 5 → 4 | 0 → 1 of 40 | 3 → 2 of 80 |
| Esme | 37 → 36 | 0 | 3 → 4 | 16 → 13 | 0 | 4 of 80 |
| Frej | 36 → 35 | 3 → 4 | 1 | 1 | 0 → 1 of 40 | 2 of 80 |
| Gry | 28 → 26 | 2 | 10 → 12 | 26 → 31 | 0 | 2 of 80 |
| Holger | 39 → 37 | 1 → 2 | 0 → 1 | 2 → 3 | 0 | 4 → 3 of 80 |

Ada's and Bruno's rows and every `medium` against `easy` row are unchanged. Cleo's 24 of 40 is the nearest to the limit (more than 20).

Crashes: `hard` crashed in 1 of 240 ladder duels before this part and in 3 after (Cleo, Dag, Frej), and in 1 of 64 series duels before and 0 after. Neither count is large enough to tell whether slinging changes how often the hard bot crashes; both are within the limit.

`ClassBalanceTest` (`ai/build/bots/klasser.md`, `klasser-neutral.md`), whose duels are half at `hard`: the asserted row, Dag's, stays inside 35–65 %: scout v fighter 56.3 → 53.8 %, scout v bomber 42.5 → 47.5 %, scout v defender 40.0 → 46.3 %, fighter v defender 48.8 → 46.3 %, bomber v defender 53.8 → 56.3 %, fighter v bomber 52.5 % unchanged; on the clock 42 → 44 of 240. The other personalities' rows, reported and not asserted, moved by up to 7.5 points; Holger's scout v defender (63.7 → 70.0 %) and fighter v defender (65.0 → 67.5 %) went outside the band, and no row came inside it. On the clock: Ada 9 → 11, Cleo 216 → 215, Esme 103 → 120, Frej 6 → 9, Holger 23 → 25.

Unchanged: `PersonalityTest` (`personalities.md`), `TeamBalanceTest` (`lag.md`, medium bots), the medium duel's reference sum in `MatchDeterminismTest`, and `DuelBotKitTest`.

**`LaserOnlyInTheGameTest` (`client-core`, FX_R06.12)** plays one match of the rule set "Bara laser" with two `hard` bots on Månringen and asks that both fire the laser before one is shot down, within 120 s. Without the rule on the body's distance it failed: the two bots start as mirror images, the big planet straight between them; both slung round it the same way and then circled it on opposite sides, out of the laser's reach of each other, for the rest of the match. Values of the sling (`slingPass` 1.4 to 2.5, `slingEntry` 0.5 to 1.0, `slingGiveUp`, `slingRest`, `slingLook`) did not mend it without a crash share over the limit. With the rule neither slings at the start, as each is as far from the planet as the other, and the test passes as before this part. Whether both fire before the first hit in that match depends on how they meet, as `0113` says of the duel bot and the laser.

Two other rules were tried and taken out again, because the test still failed on "ship 1 fired" (the first to line up shot the other down before it fired): going round a body that lies exactly on the line, from rest, on its side of lower x; and, after a body has hidden the target for some seconds while both are in its near zone, going round it to meet the target on the body's side of lower x.

`curveSpan` is 1.3, not the 1.05 first written. It was raised when the four-seed series gave 3 hits while it aims by its search with 1.05 and 7 with 1.3, and the reason then given, that a wider search finds a heading 1.05 missed, does not hold: the flight-lab review found the count not monotone in the span (1.2 gave 3, 1.4 gave 5) and moved as much by changes that have nothing to do with it. Over sixteen seeds the two spans give the same: 1.05 gives 32 hits while it aims by its search (151 shots, 2 round a body), 1.3 gives 33 (163 shots, 2 round a body). 1.3 is kept only because every table in this record is measured with it; the series does not favour either. The cost bound does not change.

## Not checked

- Whether a bot that slings and bends its shots is more fun, or feels harder, to play against. That is the W9b human check.
- A sling round a body that moves (the moons): the bot slings only round a body that stands still.
- A sling in the team modes, and by a computer ship: neither slings.
- The curved aim in the team modes: it is used there, and measured once by the gate's flight-lab review, but no series asserts it.
- The curved aim against a target under thrust: it predicts the target coasting, as the path aim does.
- Hits with shots bent round a body on the shipped duel levels: the series shows 2 in 64 duels of `hard`, too few to assert. FX_R12.05's plan asks for curved hits in a measured series of bot matches; only the purpose-built scene shows them.

## How to try it

The sling:
1. Spela.
2. Läge: Duell. Bana: Tvillingarna. Regler: Modern.
3. Spelare 2: step the row until it shows "bot {name}, svår", a named opponent at the hardest level.
4. Starta.

The bot starts in the far corner; the line to you passes both planets. It chooses at once to swing round the nearer one and comes out of the sling with its speed raised. A `medel` bot on that route also falls round that planet, and often earns the sling bonus too, by chance; the difference is that `svår` heads for its pass on purpose and goes round it closer (about 460 e from the planet's centre, against 580–790 e for `medel`, as the requirements audit measured).

The aim round a planet: as above, with Bana: Månringen. Keep the big planet between you and the bot, within about 1 800 e of the bot (its gun's reach). Where the path aim's shot would strike the planet, `svår` searches for a shot that passes close by the planet's rim and fires that, or holds its fire. Both levels still fire into the planet at times: `svår` 4.0 % of its gun shots, `medel` 6.0 %, in 32 duels on Månringen as the requirements audit's second round measured them (`docs/waves/W9b/krav-h.md`); so the difference is a matter of degree, and what to look for is `svår`'s shot passing the rim. A shot that goes round the planet onto you, with the planet on the straight line, is rare in the series (2 of 33 hits while it aims by its search, both grazes a few e deep).

## Questions for the customer, at W9b's human check

1. "Datorstyrda skepp": should the computer's ships in Vågor and the missions also sling and bend their shots at the hardest level, or, as now, only the duel's bots and the named opponents? The named opponents of the team modes bend their shots but do not sling; is that right? The answer is wanted before the W9b gate: a choice per kind of ship may need a flag in bots format 5, which freezes there, as `slings` is per level.
2. A curved shot: the bot now bends its shots round a body that is in the way. The game's aerobatics count a curved shot only when gravity has turned it 30° or more, which the shipped duel levels rarely allow with the cannon (a shot that grazes Tvillingarna's planets is turned by at most 11°, Månringen's by 16°). In `BotTricksTest`'s scene, built for it, the bot's shots round the planet turn 26–28°; on the shipped duel levels its shots along a searched aim mostly pass the rim, turned a few degrees. Is a shot bent round or past a planet onto its target what you meant, or should the bot seek the 30° shot?
3. Should the hard bot sling also under the classic rules, which give no sling bonus? Now it does: the way round a planet is still a way to its target. The answer is wanted before the W9b gate: a choice by the rules may need a flag in bots format 5, which freezes there.
4. Should the hardest level always hold its fire rather than fire into a planet, as now, or keep firing to keep the target dodging?
5. The plan for FX_R12.05 asks for curved hits in a measured series of bot matches. The series shows the bot aiming by its search and hitting while it does, but its hits round a body are 2 grazes in 64 duels, and it does not tell its hits from those the path aim would have made. May the quick scene's hits round a planet (`BotTricksTest`, a scene built for it) stand in for that, or should the series show more before the requirement is `klar`?

## What part H did not take up

Added at the W9b gate, 2026-12-18 (the gate's requirements audit, B4; flight-lab review, B2; architecture review, N4). Earlier part notes left five pieces of bot behaviour to part H. This part took up none of them. Each of `0113` to `0116` has an addendum of the same date that says so.

- **The hesitant laser bot** (`0113`): under "Bara laser" the duel bot still fires the laser only when its nose lines up, and the curved aim leaves a beam out. `0113` question 4.
- **The shield's sides** (`0114`): the bot counts on its weakest part, but does not turn a strong side to the enemy or seek out a weak one.
- **Wormholes** (`0115`): the bots predict every flight as if there were no mouth, and the sling and the curved aim follow none. `0115` question 3.
- **Walls that wear** (`0116`): the bots see the walls as built, so they neither use nor make holes, and steer clear of rock already gone. `0116` question 6.
- **A crewed mother ship** (`0117`): what the bots do with one is handled in `0117`'s addendum for the W9b gate.

The first four are open. The fifth is `0117`'s.

## Reviews of part H

Round 1, at `2e9c756d` (merged with `w9b` as `e7112844`). Reports: `docs/waves/W9b/flyglabb-h.md`, `arkitektur-h.md`, `krav-h.md`. No reviewer found a **Hinder**.

- **The flight lab (`flyglabb-domare`):** the lab's 103 of 103 rows met, the sum unchanged; every table reproduced; easy and medium fly as before. **B1:** the bent-hit limit sat in the noise, and the reason given for `curveSpan` 1.3 was wrong. Answered: the series runs 16 seeds and counts the gun's hits only; its limits are set at about half of what is measured; the reason for 1.3 is corrected. **N1:** the quick sling test now also needs gas while slinging, planted against. **N2:** `slingEntry` is said to be inert on these maps. **N4:** the crash summary is corrected. **N3, N5, N6, N7:** noted; N3 bears on question 2, N6 (no headroom in the climb-away check) is for a level made in the editor.
- **The architecture review (`arkitekturvakt`):** **B1:** a personality could scale `curveHeadings` and `curveNarrow`. Answered: `BotsDef.WHOLE_VALUES`, read by both the format's check and `PersonalityTest`, refuses it, held by a test, planted against. **B2:** that a computer ship never slings or bends a shot had no test. Answered: a quick test, planted against. **B3:** `Bots.duel`, `rival` and `computer`'s Javadoc now give the sling and the bent aim. **N1:** `moduler.md`'s `ai` row is updated. **N2** (the near zone's 3 radii copied from the simulation), **N3** (the unused format-4 constructor), **N4** (the bot's counters public for tests): noted.
- **The requirements audit (`kravrevisor`):** `pågår` right. **B1:** the series' "bent hits" were shots grazing the rim, whose straight line cleared the planet. Answered: the series now counts hits round a body apart, and finds 2 in 64 hard duels, too few to assert; the series asserts hits along an aim searched for when a body was in the way, the test's name and this note say only that, and the quick scene holds hits whose straight line goes through the planet. Curved hits round a body in a measured series are therefore not yet shown. **B2, N4:** "How to try it" uses the menu's words, shows the bent aim on Månringen and says what medium does by chance. **N1:** bombs are no longer counted. **N2:** in question 2. **N3:** answered with the architecture review's B2.

Round 2, at `929ff1e3`. No reviewer found a **Hinder**; every round-1 finding is closed but those noted.

- **The flight lab:** the lab unchanged; every table reproduced to the count; the series' new limits sit 9 counts and more clear of ten neighbouring settings, and plants that break the tricks fail it. **R2-N1:** a body is taken where it stood at the hit, which `BentShots` now says. **R2-N2:** the quick test's gas while slinging is a weak check, backed by the series. Noted.
- **The architecture review:** **R2-N1:** a test now ties `BotsDef.WHOLE_VALUES` to the record and to the format's refusal of a fraction, planted against; the other direction is left to review. **R2-N2:** `moduler.md`'s `format` row names bots format 5. **R2-N3:** `Personalities.scaled` passes over a whole value, held by a test, planted against.
- **The requirements audit:** `pågår` right. **R2-B1:** the series' hits along a searched aim did not tell a found heading from the path aim. Answered: the test, its Javadoc and this note now claim only hits while the bot aims by its search. **R2-B2:** "How to try it" says both levels fire into the planet at times, and measures the reach from the bot. **R2-N1:** the requirement section names the missing series proof; question 5 asks whether the quick scene may stand in for it. **R2-N2:** `BentShots` calls a line through a body a sign, not a proof.

## Requirements

FX_R12.05 stays `pågår`. Two things are missing before it can be `klar`: the W9b human check, since whether a bot at the hardest level slings and bends its shots as a player would expect is a person's judgement; and a measured series that shows curved hits round a body, which this one does not (see Not checked), unless the customer answers question 5 that the quick scene may stand in for it.

## Addendum, 2026-12-19: the customer's answers

The customer answered questions 1, 3 and 5 of "Questions for the customer" in the chat, each to keep what is built; question 5 so that `BotTricksTest`'s scene may stand in for curved hits in the series. `0121` records each question and answer word for word, and what they do and do not decide. Nothing in this note's decision changes.
