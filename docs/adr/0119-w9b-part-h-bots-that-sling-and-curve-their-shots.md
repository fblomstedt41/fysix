# 0119 W9b part H: bots that sling and curve their shots

**Status:** in force. 2026-12-18, wave W9b, part H (`0111`). Written in English at the customer's request. Changes the bots' data format (version 5: ten values in `BotsDef.Behaviour`, the flag `BotsDef.Level.slings`, the aim `BotsDef.AIM_CURVED`) and what `ai.api`'s `Bots.duel` and `Bots.rival` make of it; no signature of `ai.api` changes. `0118` is part G's.

## Context

FX_R12.05 (Kan, Förslag): "På högsta svårighetsgrad ska datorstyrda skepp kunna använda slungor och krökta skott." The plan's proof: "på högsta nivån slungar sig boten runt en kropp och träffar med krökta skott i en uppmätt serie botmatcher, med frö; lägre nivåer gör det inte" (`docs/genomforandeplan.md`, W9b).

Until now the hard level's aim followed the shot's and the target's predicted paths (`AIM_PATH`, `0063`), but nothing in the bot chose a way round a body, and a shot that the path aim sent into a planet was fired anyway. The requirement does not say:
- which computer ships: the duel's bots, the named opponents, or also the computer's ships in Vågor and the missions;
- what a sling is to the bot: the simulation knows two, the sling bonus (FX_R04.14) and the aerobatics `SLING` (a quarter turn in a body's near zone, FX_R13.05);
- what a curved shot is: the aerobatics `CURVED_SHOT` counts a hit with a shot gravity turned by 30° or more (FX_R13.05);
- what "lower levels do not" means, when any ship may fly a sling or bend a shot by chance.

Each choice below is the builder's (`0111`), for the customer to change.

## What the bots did by chance before

Measured on the code before this part (the parent `80285cde`), in the series below (`BotTricksSeriesTest`'s duels, without its counts of what the bot chose): each level against itself on Tvillingarna and Månringen under the modern rules, the game's named opponents in turn, 8 duels a level and map, 16 ships.

| Level | Map | Sling stunts | Sling bonuses | Curved hits (≥ 30°) | Hits | Duels with a crash |
|---|---|---|---|---|---|---|
| easy | Tvillingarna | 18 | 34 | 0 | 579 | 0 of 8 |
| medium | Tvillingarna | 20 | 34 | 1 | 554 | 0 of 8 |
| hard | Tvillingarna | 22 | 40 | 0 | 432 | 0 of 8 |
| easy | Månringen | 17 | 22 | 1 | 561 | 0 of 8 |
| medium | Månringen | 24 | 41 | 0 | 571 | 0 of 8 |
| hard | Månringen | 15 | 24 | 1 | 416 | 1 of 8 |

Every level slings past a planet by chance: a pass through a near zone at half the escape speed, which a ship falling toward a planet has, earns the bonus. So "lower levels do not" cannot mean that a lower level is never given a sling; it means that a lower level never chooses one, and never searches for a bent shot. Hits with a shot turned by 30° are rare at every level: a shot at the cannon's 600 e/s that grazes a body's surface is turned by at most 2·asin(1 / (1 + v²/(gR))), a hyperbolic pass with the pull falling as the square of the distance: 11° by Tvillingarna's planets (gR = 38 400 e²/s²) and 16° by Månringen's (60 000). A 30° turn takes gR of about 126 000, or a shot that leaves slower than the cannon's speed, fired against the ship's own motion. The few such hits above are likely of that kind; that was not checked.

## Decision

**Only the duel's bots, at the level whose data says so.** `Orders` gains `tricks`: true for the duel bot (`Bots.duel`, both kinds) and the named opponent (`Bots.rival`), false for a ship the computer flies (`Bots.computer`). A computer ship of the level `hard` aims by the path as before and never slings (question 1).

**The data says which levels do it.** Bots' format 5:
- `Level.slings`: whether a duel bot of the level slings; shipped true only for `hard`.
- the aim `curved` (`BotsDef.AIM_CURVED`): the path aim, and the search below when a body is in the shot's way; shipped only for `hard`, whose aim was `path`.
- ten `Behaviour` values, below.

`BotsV4ToV5` gives a file of version 4 the shipped values, `slings` false on every level, and each level its own aim: a version 4 file flies exactly as it flew. It refuses a version 4 file that names a field of version 5, or the aim `curved`. The format 4 constructors of `Behaviour` and `Level` do the same. `DataChecks.bots` names a value out of its range.

| Value | Shipped | Range | Meaning |
|---|---|---|---|
| `slingPass` | 2.0 | above 1, below 3 | the pass it aims for, at most this many of the body's radii from its centre |
| `slingEntry` | 0.6 | positive | the speed it comes at the body with, as a share of the escape speed from the surface, at least the cruise speed |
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

**The cost is bounded.** A decision of `hard` follows at most 7 paths without the tricks (one for keeping out of a crash, three for the path aim, three for a bomb), one for the sling, and `2 + curveHeadings + 2 × curveNarrow` for the curved aim: 46 with the shipped values, whatever the field holds. `DataChecks` caps `curveHeadings` at 64 and `curveNarrow` at 16.

**No random draws are added**, and `easy` and `medium` fly exactly as before: the medium duel of `MatchDeterminismTest` keeps its reference sum.

## Tests

- `BotTricksTest` (`ai`), tagged FX_R12.05, about two seconds: the game's duel bot with all its kit, against a ship that does nothing, four seeds that move the start places:
  - on a planet like Tvillingarna's between them, `hard` chooses a sling and is given the sling stunt and bonus while it flies it in at least three seeds, and does not crash;
  - on a small heavy planet between them, both ships just beyond its pull, `hard` searches, finds bent shots, and hits with at least two shots fired along them in at least three seeds;
  - `easy` and `medium` never choose a sling, never search, and fire no bent shot, in both scenes; their data neither slings nor aims curved;
  - no decision of `hard` follows more paths than the bound above, and one of the lower levels no more than 7;
  - two `hard` bots on Månringen under the rule set "Bara laser", which start facing each other across the planet, come within 1 000 e of each other with no body between them within 30 s (16.2 s measured, with two seeds). With the rule on the body's distance planted out, both sling round the planet and they are not within reach after 30 s; in the whole match they never were.
- `BotTricksSeriesTest` (`ai`, slow), tagged FX_R12.05: the measured series. The game's named opponents (each in turn by the seed) in fighters with all their kit, each level against itself, on Tvillingarna and Månringen under the modern rules, from both start places with four seeds each: 16 duels and 32 ships a level, up to 180 s each. The report is `ai/build/bots/slungor.md`. It asserts that `hard` is given the sling stunt and the sling bonus while it flies a sling at least 20 times each over both maps (38 and 37 measured); that it hits at least 4 times with shots fired along a bent aim (7 measured); that `easy` and `medium` never choose a sling, never search and fire no bent shot; and that `hard` dies of a planet or a wall in no larger share of its duels than `BotLadderTest` allows (`MOST_CRASHES`, 7.5 %; 0 of 16 measured). The least numbers are about half of what was measured, so that a change elsewhere in the bots does not fail them by a few counts.
- `BotsFormatTest` (`format`), tagged FX_R18.07 and FX_R19.05: the shipped file has three levels, of which only `hard` slings and aims curved; the version 4 sample (`data/v4/bots.json`) reads with the shipped values, every level `slings` false and `hard` aiming by the path; a file of version 4 naming a field of version 5, or the aim `curved`, is refused; each new value out of its range is named. The tests of versions 1 to 3 compare their levels with the shipped levels as a version 4 file has them.

The measured series, at the end of this part:

| Level | Map | Slings chosen | Stunts / bonuses while slinging | Stunts / bonuses otherwise | Curve searches | Bent aims found | Shots fired along them | Their hits | Curved hits (≥ 30°) | All hits | Duels with a crash |
|---|---|---|---|---|---|---|---|---|---|---|---|
| easy | Tvillingarna | 0 | 0 / 0 | 18 / 34 | 0 | 0 | 0 | 0 | 0 | 579 | 0 of 8 |
| medium | Tvillingarna | 0 | 0 / 0 | 20 / 34 | 0 | 0 | 0 | 0 | 1 | 554 | 0 of 8 |
| hard | Tvillingarna | 31 | 31 / 30 | 7 / 12 | 887 | 17 | 5 | 0 | 0 | 422 | 0 of 8 |
| easy | Månringen | 0 | 0 / 0 | 17 / 22 | 0 | 0 | 0 | 0 | 1 | 561 | 0 of 8 |
| medium | Månringen | 0 | 0 / 0 | 24 / 41 | 0 | 0 | 0 | 0 | 0 | 571 | 0 of 8 |
| hard | Månringen | 16 | 7 / 7 | 18 / 35 | 1732 | 96 | 17 | 7 | 0 | 418 | 0 of 8 |

`easy` and `medium` count exactly what they counted before this part, row for row. `hard`, both maps together: sling stunts 37 → 63 (38 of them in a sling it chose), sling bonuses 64 → 84 (37 chosen), curved hits (≥ 30°) 1 → 0, hits 848 → 840, duels with a crash 1 → 0. Its bent shots hit only on Månringen, whose planet is the larger.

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

`ClassBalanceTest` (`ai/build/bots/klasser.md`, `klasser-neutral.md`), whose duels are half at `hard`: the asserted row, Dag's, stays inside 35–65 %: scout v fighter 56.3 → 53.8 %, scout v bomber 42.5 → 47.5 %, scout v defender 40.0 → 46.3 %, fighter v defender 48.8 → 46.3 %, bomber v defender 53.8 → 56.3 %, fighter v bomber 52.5 % unchanged; on the clock 42 → 44 of 240. The other personalities' rows, reported and not asserted, moved by up to 7.5 points; Holger's scout v defender (63.7 → 70.0 %) and fighter v defender (65.0 → 67.5 %) went outside the band, and no row came inside it. On the clock: Ada 9 → 11, Cleo 216 → 215, Esme 103 → 120, Frej 6 → 9, Holger 23 → 25.

Unchanged: `PersonalityTest` (`personalities.md`), `TeamBalanceTest` (`lag.md`, medium bots), the medium duel's reference sum in `MatchDeterminismTest`, and `DuelBotKitTest`.

**`LaserOnlyInTheGameTest` (`client-core`, FX_R06.12)** plays one match of the rule set "Bara laser" with two `hard` bots on Månringen and asks that both fire the laser before one is shot down, within 120 s. Without the rule on the body's distance it failed: the two bots start as mirror images, the big planet straight between them; both slung round it the same way and then circled it on opposite sides, out of the laser's reach of each other, for the rest of the match. Values of the sling (`slingPass` 1.4 to 2.5, `slingEntry` 0.5 to 1.0, `slingGiveUp`, `slingRest`, `slingLook`) did not mend it without a crash share over the limit. With the rule neither slings at the start, as each is as far from the planet as the other, and the test passes as before this part. Whether both fire before the first hit in that match depends on how they meet, as `0113` says of the duel bot and the laser.

Two other rules were tried and taken out again, because the test still failed on "ship 1 fired" (the first to line up shot the other down before it fired): going round a body that lies exactly on the line, from rest, on its side of lower x; and, after a body has hidden the target for some seconds while both are in its near zone, going round it to meet the target on the body's side of lower x.

With the rule, `curveSpan` went from 1.05 to 1.3: with 1.05 the series' bent hits came to 3, under its least 4; with 1.3 (or 32 `curveHeadings`, which would cost 8 paths more a decision) they came to 7. A wider search finds the heading round the larger planet that 1.05 missed. The cost bound does not change.

## Not checked

- Whether a bot that slings and bends its shots is more fun, or feels harder, to play against. That is the W9b human check.
- A sling round a body that moves (the moons): the bot slings only round a body that stands still.
- A sling in the team modes, and by a computer ship: neither slings.
- The curved aim against a target under thrust: it predicts the target coasting, as the path aim does.

## How to try it

1. Spela.
2. Läge: Duell. Bana: Tvillingarna. Regler: Modern.
3. Spelare 2: bot, Svårighetsgrad: svår.
4. Start the match.

The bot starts in the far corner; the line to you passes both planets. It swings round the nearer one and comes out of the sling with its speed raised. Hide behind a planet within about 1 800 e of it, and it may fire past the planet's rim rather than at it. Played at `medel`, the same bot flies straight at you.

## Questions for the customer, at W9b's human check

1. "Datorstyrda skepp": should the computer's ships in Vågor and the missions also sling and bend their shots at the hardest level, or, as now, only the duel's bots and the named opponents?
2. A curved shot: the bot now bends its shots round a body that is in the way. The game's aerobatics count a curved shot only when gravity has turned it 30° or more, which the shipped duel levels rarely allow with the cannon (a shot that grazes Tvillingarna's planets is turned by at most 11°, Månringen's by 16°). Is a shot bent round a planet onto its target what you meant, or should the bot seek the 30° shot?
3. Should the hard bot sling also under the classic rules, which give no sling bonus? Now it does: the way round a planet is still a way to its target.
4. Should the hardest level always hold its fire rather than fire into a planet, as now, or keep firing to keep the target dodging?

## Requirements

FX_R12.05 stays `pågår` until the W9b human check: whether a bot at the hardest level slings and bends its shots as a player would expect is a person's judgement.
