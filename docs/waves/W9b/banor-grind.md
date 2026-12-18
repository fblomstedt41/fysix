# W9b gate: levels and missions review

Reviewer: the levels and missions reviewer (`.claude/agents/ban-och-uppdragskritiker.md`), on 2026-12-18, in a detached worktree at `02a1e42a` (`w9b` with parts A–H merged). Written in English at the customer's request; names of levels, missions and machine values are kept in Swedish.

## Verdict

**No Hinder. Two Brister, five Notes.**

- No shipped mission can lock because of W9b. All 13 are still won by their scripts, with three stars.
- The one new level, Moderskeppen, is built as its description says and is exactly mirrored.
- **B1:** a mother ship at the helm can wedge itself in a corner of the field for good, and its crew cannot leave it.
- **B2:** no shipped level has a wormhole, and nothing tells the person at the human check how to try one in a duel.

## What W9b changed under `assets/`

`git diff --name-only $(git merge-base 02a1e42a w9) 02a1e42a -- assets/levels assets/missions assets/campaigns` lists 14 level files. No mission or campaign file changed.

- **New:** `levels/moderskeppen.json` (part F, `071c18a1`, `f02b093e`).
- **Migrated, 13 files:** belagringen, blyklotet, budvagen, depan, harden, jatten, kometbanan, kristallringen, manporten, novan, ovningsfaltet, skuggsidan and sparren. I read the whole diff. Each change is one of three: `formatVersion` 9 → 10, `"wormholes" : [ ]`, and `"toughness" : 0.0` on each wall's material. Nothing else moved: no body, object, start point or text.
- **Not rewritten:** the other 17 level files keep versions 5, 7 or 9 and are migrated when read (`0115`).

**Checked:** no file under `assets/levels` has a wormhole, and no wall has a toughness above 0. So wormholes and worn walls change no shipped level or mission. There are no "wormhole levels" to review.

## What I ran and read

**Read:**

- The role file, `CLAUDE.md`, and ADRs `0111`–`0119`.
- `MotherShips.move` and `fits` (`sim/.../internal/MotherShips.java:476–668`).
- `Crews.of` and how `GameMatch` builds the pilots and crews.
- `TeamPlay.starts`, `DuelSetup.teamOf` and `ruleSet`, and `GameData.standardRules`.
- The description checks in `ShippedLevelsTest` and `TeamLevelsTest`.
- The class `enemy-carrier.json` and the weapon `spreader.json`.

**Ran.** The machine was loaded: load average 24 at the start. I ran nothing but the targeted tests below and my probes.

| Run | Result |
|---|---|
| `:client-core:test` with `ShippedLevelsTest`, `ShippedMissionsTest`, `TeamLevelsTest`, `CrewedMotherShipGameTest`, `BelagringenTest`, `FlyktenTest`, `ShippedMissionChaosTest` (quick), `MissionTogetherTest`, `TeamClassesGameTest`, `TeamGameTest` | 5 + 7 + 2 + 3 + 7 + 9 + 5 + 3 + 6 + 5 tests, 0 failures (13:40 UTC) |
| `:ai:test` with `GravityRolesTest`, `DuelLevelsTest`, `TeamBotsTest`, `ComputerShipsTest`, `BotTricksTest` | 7 + 4 + 10 + 16 + 6 tests, 0 failures (13:40 UTC) |
| The editor's check (`LevelCheck.check` with `ShippedMatches.play`) on all 31 files under `assets/levels`, by a probe of mine | 0 problems in every file |
| A crewed Moderskeppen: the helm points at a corner with full throttle, then tries to get out (probe) | B1 |
| Bot matches on Moderskeppen, 300 s each: 2, 4 and 8 medium bots in teams, teams swapped, Strid alone with 4 and 6, and Dubbelstjärnan with 4 as a baseline (probe) | N2, N3 |

**About the probes.** They were scratch code in my session folder, compiled against the built classes and the client-core test classes. They are not in the repository.

**Not run:** the slow chaos run, the soak, `BotLadderTest`, `BotTricksSeriesTest` and `ClassBalanceTest`. For part H's effect on the duel levels I rely on the numbers in `0119`. I did not re-measure them.

## Missions

**Every shipped mission is still won by its script.** `ShippedMissionsTest.everyShippedMissionHasAScriptThatPlaysItThrough` passed: all 13 missions, three stars and every goal done. The quick chaos run passed, and so did `BelagringenTest` and `FlyktenTest`.

What each W9b part could do to a mission, checked in code or ADR:

- **A, side thrusters.** Only the scout has them. A mission's player flies the fighter (`Pilot.forMission`), and the computer's classes have none. A guard does not see their exhaust (`0112`). No effect.
- **B and C, Bara laser and Riktad sköld.** These are rule sets. A mission is played under `GameData.standardRules("mission")`. No rule set names the mission mode in `standardFor`, so that falls back to index 0, Modern (`GameData.java:656–663`). No effect.
- **D and E, wormholes and worn walls.** No mission level has either (checked above).
- **F, crews.** `Crews.of` crews only in the team modes. Belägringen's Härskaren stays the computer's. Its turrets book on no one, as before. `BelagringenTest` passed.
- **G, own classes.** Not offered in missions (`0118`).
- **H, bots that sling.** `Bots.computer` has `tricks` false, so the computer's ships in missions never sling or search (`0119`, held by `BotTricksTest`, passed).

I found no event that can no longer fire, no target that is missing, and no needed object that a W9b feature can now carry off.

## Levels

### Moderskeppen (new; Strid; gravity role shelter)

**Mirror.** Exact, by a half turn about the middle (3000, 2000). Team 1's start point *i* is team 0's point *i* turned 180° about the middle: (500, 1500) ↔ (5500, 2500), (500, 2500) ↔ (5500, 1500), (750, 1250) ↔ (5250, 2750), (750, 2750) ↔ (5250, 1250). Headings are 0° and 180°. The mother ships Västra (1600, 2000, 0°) and Östra (4400, 2000, 180°) mirror the same way, and the planet sits in the middle.

**The description**, claim by claim:

- **"Två lag med var sitt moderskepp":** true. `TeamLevelsTest` checks it.
- **"lagets två första människor ombord … den första vid rodret, den andra vid kanonerna. Botarna och de andra flyger egna skepp":** this is what `Crews.of` does. `CrewedMotherShipGameTest` passed.
- **"Planeten i mitten står mellan skeppen som ett skydd":** true on the line between the carriers. `TeamLevelsTest` checks it. The cover is only geometric, though (N3).

**Gravity, from the file.** The planet "mitten" has radius 220, surface gravity 60 e/s², falloff 2 and range 1100.

- **Escape speed:** at most √(2·60·220) ≈ 162 e/s, before the range's fade.
- **A fighter's engine:** about 163 e/s² (`0113`). So the planet is no trap.
- **The carriers:** each stands 1400 e from the planet's centre, beyond its range. Gravity does not move a mother ship (`MotherShips` Javadoc).
- **Start points:** all are 2250 e or more from the centre. At the start, no ship feels any pull.

**Bots.** Bots never crew. In my probes the carriers guarded, untouched, for the whole of every match. Every match was played: scores 12–4, 5–10 (teams swapped), 26–12, 16–10 (8 bots, swapped) and 5–1 (2 bots). The kills were by shots, and none of the bots stood stuck anywhere. N2 covers the deaths against the carriers.

**Getting out with the engine.**

- **A fighter:** nowhere is it held. There are no walls, the edge is a wall, and the one planet pulls 60 e/s² at most.
- **A crewed carrier:** it can be wedged (B1).

### The other 30 files

None plays differently because of the files: the 13 rewritten ones changed only in the migration fields listed above. What can have changed is how the simulation and the bots play them:

- **Duel levels at `hard` (part H).** The duel bot slings only round a body that stands still. Of the duel levels, only Tvillingarna (väster, öster) and Månringen (mitten) have one. Grottan, Gruvan and Bastionerna have no bodies at all, so the hard bot flies them as before. `0119` measured Tvillingarna and Månringen: the hard bot crashed in 0 of 64 series duels, and the ladder's limit of 7.5 % still holds. `DuelLevelsTest` and `GravityRolesTest` passed.
- **Team levels.** Bots do not sling in the team modes. Of the team levels, only Moderskeppen has a mother ship.
- **The format.** The editor's check finds no problem in any file. The shipped levels read through `ShippedLevelsTest` (all files, including the 17 old-version ones migrated on reading).

## Findings

### B1 (Brist): a crewed mother ship can wedge itself in a corner of the field for good

**What.** On Moderskeppen, with Västra crewed at the helm, my probe pointed the helm at the south-west corner (0, 0) with full throttle.

- At 120 s Västra stopped at (142.8, 144.1), heading −134.7°.
- From 240 s to 420 s the helm tried every control in turn: pointing at the planet with full throttle (60 s), full right turn with throttle (40 s), full left turn with throttle (40 s), and full right turn without throttle (40 s).
- In those 180 s it moved 0.1 e and turned less than 1°. It is stuck for the rest of the match.
- The north-east corner gave the same: stuck at (5828.2, 3883.2), heading −17.5°, through every control.
- Aimed at (0, 400) and at (300, 0), it ground along the wall a few tens of e at a time and stuck again at each stop.

**Where.** `MotherShips.move` (`sim/.../internal/MotherShips.java:563–577`) tries only two things:

- the move with the turn;
- else the turn in place.

It never tries the move without the turn. The helm's throttle has no reverse: it "asks a speed along the nose" (`0117`). With the bow circle (radius 28, 150 e ahead of the centre) nestled into a corner, any turn pushes the bow into one of the two walls, and forward goes into the corner.

**Why it matters.**

- A crew cannot leave its ship during the match (`0117`, "Not checked").
- So the team's one or two people at its posts are held in a corner until the match ends or the ship is destroyed. The gunner can still fire, but only within about 575 e of the corner.

**What would mend it.** This is for the builder; a few ways:

- also try the move without the turn;
- give the helm a reverse;
- keep a mother ship's centre a turn's room from the field's corners.

Edges and walls on other levels would also need a look. A flat wall or a round planet lets the turn free (reasoned from the geometry, not measured). A concave spot does not.

### B2 (Brist): no level to try wormholes on, and no route for the human check

**What.** No shipped level has a wormhole (checked in every file). The plan's human check says "En spelare provar … maskhålen … i en duell" (`docs/genomforandeplan.md`, W9b, "Mänsklig kontroll"). `0116` gives the worn walls a route under "How to try it": its review B3 asked for one. `0115` has no such section.

**Why it matters.** To try a wormhole, the person must work out alone how to place a pair:

- with the key `.`;
- where the check gives each mouth room for its radius plus the largest ship's, clear of walls, bodies and the paths of moons;
- then save the level under a name of their own and choose it in the duel.

Grottan and Gruvan are cramped, so not every duel level suits it. Without a route, the check may be judged on a badly placed pair, or not done.

**Proposal.** A "How to try it" in `0115`, naming a duel level and a place where a pair fits. Or a probe-like shipped level, which is question 4's ground and the customer's choice.

### N1: Strid alone on Moderskeppen gives the two carriers to slots 1 and 2

The level can be played in Strid without teams: `TeamLevelsTest` checks it alone with 2 to 8 ships.

- Alone, the setup gives place *i* the team *i* (`DuelSetup.teamOf`), so Västra belongs to slot 0 and Östra to slot 1.
- `Crews.of` crews in every team mode, played alone or not. So a person in seat 1 or 2 goes aboard, and persons in seats 3 and up fly fighters against two carriers.
- With three ships or more, place *i* starts at point *i* (`TeamPlay.starts` returns null). The first four places all start in the west, by Västra. Slot 1's ship starts 1208 e from the enemy Västra and 2900 e from its own Östra.

In my probes, Strid alone with 4 and 6 bots ended 7/2/8/6 and 5/1/5/6/3/2: no clear skew. Bots, however, never crew. The description speaks of "två lag". Whether a level with mother ships should be offered without teams is for the customer. It is close to `0117` question 8.

### N2: bots die against the carriers

In my probes, between 1 and 9 of a match's bot deaths had the cause `OBJECT` with no one booked:

- 5 of 25, and 1 of 20 with the teams swapped, with 4 bots;
- 4 of 47, and 9 of 39 swapped, with 8 bots;
- 9 of 40 and 1 of 25 in Strid alone, with 6 and 4 bots.

The only loose objects on Moderskeppen are the carriers' parts, so I take these to be bots flying into the carriers. That is assumed: I did not log which object. Dubbelstjärnan, with the same start points and no carriers, had none in two matches. These deaths score for no one. The carriers' turrets killed 0 to 3 bots a match. A person may read it as bots that do not see the carriers. Part H taught the bots nothing about mother ships (`0117`, "Not checked").

The scores of the team matches lean to team 0 in the 8-bot pair (26–12, and 16–10 swapped), but they follow the slots in the 4-bot pair (12–4 and 5–10 swapped). Four matches tell nothing about balance.

### N3: the shelter is the planet's body, not its gravity; the carriers' guns reach nothing from their posts

The file gives gravity the role shelter, and the description says the planet stands between the ships "som ett skydd". That holds as geometry. In numbers:

- The carriers' spreaders fly 450 e/s for 1.0 s, about 450 e from the muzzle. Their turrets sit up to about 125 e from the centre, so the guns reach about 575 e from a carrier at rest.
- The planet's rim is 1180 e from each carrier, and the other carrier 2800 e away.
- At a carrier's top speed of 25 e/s, closing to gun range round the planet takes over a minute for one helm, and about half that if both close.
- The planet's pull is 60 e/s² at its surface and none at the carriers.

So gravity itself does little here. This is the same reading as Fyrklövern's "planeterna står mellan lagen", accepted at W8 (W8, `banor-runda-2.md`). Whether the crews' slow approach is fun is for the human check.

### N4: own classes are judged against the levels by their size only

Saving an own class checks that it fits every level's start points: radius below 9.97 e, for Vågbrytaren (`0118`). It does not judge the engine against the levels' gravity. Each level's gravity role, and a description's "can climb out" (e.g. `TeamLevelsTest`'s claims, measured with the fighter's engine), are judged with the shipped classes.

An own class whose acceleration is below a body's surface gravity cannot climb away from it. That is 120 e/s² at Tvillingarna's two planets, 100 at Månringen's and 60 at Moderskeppen's. A player who builds such a class has chosen it. A bot in a seat flies whatever class it is given, though (`0118` question 5), and may sit for the whole match. This is the ground of `0118` question 4.

### N5: wormholes and worn walls in player-built missions are unchecked

`0115` and `0116` leave a level with wormholes or worn walls in a mission unchecked ("Not checked"). The editor lets a player build one. Two cases can read wrongly to a mission author:

- a tether snaps at a mouth, so a cargo run through a wormhole needs a new hook at the far side;
- a gate crossed in the same step just before a mouth does not count (R2-N1).

I found no way for either to lock a mission:

- the cargo can be hooked again;
- the check keeps each mouth inside the field and clear of walls and bodies, so nothing is thrown out of the level (FX_R07.13).

A wall that wears under a pad or a landing zone could let a landed ship fall (`0116`). That is read from the ADR; I did not play it.

## What I cannot judge

How the crewed carrier, the wormholes, the worn walls, the side thrusters and the slinging bot feel to play is the W9b human check. So is whether Moderskeppen is fun at the carriers' 25 e/s.

## Round 2

Reviewer: the same, on 2026-12-18, in a detached worktree at `2bb08ee9` (branch `w9b-gate`: `w9b` with parts A–H, then the gate fixes `41fd894b`, code, and `7372a62a`, docs). I read `git diff 02a1e42a 2bb08ee9`. The machine was loaded (load average 83–116 during my runs), and the full suite runs in another worktree, so I ran no `check`: only the targeted tests, my probes and two planted faults below.

### Verdict, round 2

**No Hinder. One Brist (R2-B1), two Notes.** Round 1's B1 and B2 are closed. Every shipped mission is still won by its script.

### What changed under `assets/`

Nothing. `git diff --name-only 02a1e42a 2bb08ee9 -- assets` is empty. Still no level has a wormhole or a wall that wears. Only Moderskeppen (Strid) and Belägringen (a mission, its Härskaren on a path) have mother ships.

### What I ran

| Run | Result |
|---|---|
| `:sim:test` `CrewedMotherShipTest`; `:ai:test` `CrewedMotherShipBotsTest`, `TeamBotsTest`; `:client-core:test` `ShippedMissionsTest`, `ShippedLevelsTest`, `TeamLevelsTest`, `CrewedMotherShipGameTest`, `BelagringenTest` | 13, 1, 11, 7, 5, 2, 3, 7 tests, 0 failures (15:32–15:33 UTC) |
| Round 1's corner probe on Moderskeppen, rebuilt from my scratch copy, extended to all four corners (probe A) | B1 closed, see below |
| Västra steered at 60 random or edge targets for 30 s each, each followed by 10 s of turning in place and 20 s toward the nearer home side (probe B) | B1 closed |
| Both carriers crewed and steered at the same point near the north and the south edge, then turned and sent home (probe C) | B1 closed |
| Västra steered for 300 s at the planet's centre, at Östra and at points beyond the planet, then turned in place and sent home (probe D) | B1 closed; R2-N2 |
| Plant 1: the room rule off (`keepRoom = false` in `MotherShips.move`), with `CrewedMotherShipTest` and probe A | R2-B1 |
| Plant 2: `getsAway` always fails, with `CrewedMotherShipTest` | caught |

The probes were scratch tests in `ai/src/test`, removed after each run. Both plants were reverted. `git status` was clean after each.

### Round 1's B1: closed

**The fix.** In `MotherShips.move` (`sim/.../internal/MotherShips.java:567–590`), a carrier at the helm with an engine does two new things:

- It keeps its room to turn round: it does not move to where the circle its standing parts sweep (radius 178 e for the shipped carrier: the bow, 150 + 28) would not lie clear.
- It gets away (`getsAway`, `:599–613`) when it is held anyway. It tries the step ahead without the turn, then backing along its tail with the turn and without it, then ahead.

A carrier no one steers moves as before. So does Belägringen's Härskaren.

**Probe A (checked).** Driven 240 s at full throttle toward each corner and each edge spot, then given each control for 90 s:

| Aimed at | Stopped at | Middle, throttle | Full turn and throttle, right / left | Full right turn, no throttle |
|---|---|---|---|---|
| (0, 0) | (178.0, 179.6), −134.7° | 1786 e, 168° | 598 / 597 e, 180° | 0 e, 180° |
| (6000, 4000) | (5610.2, 3822.0), 24.5° | 1845 e, 175° | 394 / 434 e, 180° | 0 e, 180° |
| (0, 4000) | (178.0, 3820.4), 134.7° | 1786 e, 168° | 597 / 598 e, 180° | 0 e, 180° |
| (6000, 0) | (5610.2, 178.0), −24.5° | 1845 e, 175° | 434 / 394 e, 180° | 0 e, 180° |
| (0, 400) | (178.0, 537.2), −142.4° | 1886 e, 174° | 394 / 395 e, 180° | 0 e, 180° |
| (300, 0) | (445.2, 178.0), −129.2° | 1803 e, 165° | 395 / 395 e, 180° | 0 e, 180° |

Round 1's carrier stopped at (142.8, 144.1) and moved 0.1 e in 180 s. Now it stops with its centre 178 e from each edge, and every control gets it out. For the first four rows my numbers are the same as those `0117`'s addendum reports. The two corners `0117` did not name, north-west and south-east, are the mirror of the others to the tenth.

**Probes B, C and D (checked).**

- **B:** in all 60 cycles the carrier turned 80° in 10 s of turning in place, which is its full rate of 8°/s. Toward home it moved at least 339 e in 20 s whenever it was over 200 e away. These cycles stayed in the west half and did not reach the corners; probe A covers them.
- **C:** the two crewed carriers met with their centres 230 and 284 e apart. Each then turned (33° to 117° in 15 s) and drove 568–936 e home in 40 s. Neither held the other.
- **D:** steered at the planet's centre, at Östra, or at points behind the planet, Västra stopped 398.0 e from the planet's centre (220 + 178), as `0117` says. Then it turned 180° in place and drove 1150–1183 e home in 60 s.

### Round 1's B2: closed

`0115` now has "How to try it" (`docs/adr/0115-w9b-part-d-wormholes.md:69–82`) and a question 5 on a shipped level with a pair. `spelprov.md` part 2 A follows the same route. I checked each step against the code and data. I did not click through it, since I have no screen.

- **The strings exist** in `assets/text/sv.json`: `Maskhål`, `Par`, `Radie`, `Öppna`, `Fel och varningar`, `Spara som egen`, `Provspela`, `Läge`/`Duell`, `Bana`, `{0} (egen)`. The save status `Sparad som {0}. Spelet erbjuder den nu.` ends as the route says.
- **The key `.`** is the wormhole tool's. `EditorModel.TOOL_KEYS` (`client-core/.../EditorModel.java:92–93`) gives the 28th tool the 28th key, and `WORMHOLE` is 28th in `EditorSession.Tool`. I read this but did not press the key.
- **Defaults.** A placed mouth has radius 40 (`assets/data/editor/defaults.json:262–267`).
- **Pairing.** The second mouth placed pairs with the first unpaired one, both ways (`Editor.pairedMouth`, `editor-core/.../Editor.java:270–283`).
- **The places fit Grottan** (`levels/grottan.json`, 7000 × 4500, modes `duel`).
  - (2400, 800) lies 700 e from the floor and 900 e from the pillar (x 3300–3700, y 100–1500).
  - (4600, 2200) lies 640 e from the shelf's east end (4200, 2700), 1140 e from the pillar's top corner, and over 1700 e from the east cliff.
  - Both are far more than a mouth's 40 e plus a ship's radius from every wall and start point. Grottan has no bodies.
  - I did not run the editor's check on a copy with the pair. That the check names nothing is assumed, on the clearances above.

### Missions

Every shipped mission is still won: `ShippedMissionsTest` passed (7 tests, among them `everyShippedMissionHasAScriptThatPlaysItThrough`), and so did `BelagringenTest`. The two code changes cannot reach a mission:

- **The helm's new moves** need a person at the helm (`helm[m] != Crew.NONE`, `MotherShips.java:568`), and `Crews.of` crews only in the team modes.
- **The bots' new target**, a crewed carrier's part (`DuelBot`), needs a team mode, a hunter, and a mother ship with someone aboard.

No mission, level or campaign file changed.

### Findings, round 2

#### R2-B1 (Brist): the test for B1 stays green with the half of the fix that frees Moderskeppen's north-east corner removed

**What.** I planted the room rule off: `boolean keepRoom = false;` at `MotherShips.java:569`, which leaves only `getsAway`.

- `CrewedMotherShipTest` passed, all 13 tests, `theHelmGetsTheShipOutOfACornerOfTheFieldItWasDrivenInto` (`sim/.../CrewedMotherShipTest.java:496`) among them.
- With the same plant, probe A on Moderskeppen stuck Västra in the north-east corner again. It stopped at (5741.6, 3882.0), heading 24.5°.
  - Pointed at the middle with full throttle, it moved 87.5 e and turned 42° in 90 s.
  - With a full right turn and throttle, it did the same: 87.5 e and 42°.
- The south-west corner, and the left turn in the north-east, still got out with `getsAway` alone.

The other half is held: planting `getsAway` to always fail made the test fail ("from the edge, … turned it 46.9 degrees", the case at `:525`).

**Why it matters.**

- The room rule is what frees the carrier in the corner that round 1 found stuck.
- The test's north-east case (`:506`) drives straight in at 45° in a square field of 4000. That is symmetric, and `getsAway` alone gets out of it.
- On Moderskeppen the carrier comes in at 24.5°, and `getsAway` alone does not get out.
- So the `@Krav("FX_R03.13")` test that stands for B1 does not catch the bug coming back in the case the gate found. The claim in `0117` that the carrier's centre "keeps about 178 e from the field's edge" is held by no test.

**What would mend it.** For the builder; either of these is enough:

- a case driven in at an angle off the diagonal (Moderskeppen's 24.5° into the north-east corner, say) that checks the ship gets out;
- a check that a steered carrier stops with its centre at least its reach from the edges.

Then plant the room rule off and see the test fail.

#### R2-N1 (Note): the carrier keeps its reach from everything, so it stops sooner

The helm now stops the shipped carrier with its centre 178 e from the edges and 398 e from the planet's centre. Head on, its bow still reaches as far as before. On Moderskeppen it stopped 398 e from the planet's centre, which is where the bow's circle (150 + 28) meets the planet's. That the old code stopped there too is reasoned from the geometry, not measured. At an angle into a corner it stops farther out than before: (178.0, 179.6) against (142.8, 144.1). The guns' reach of about 575 e (round 1's N3) is unchanged, so a carrier at the edge can still fire across the gap.

On a level built in the editor, a gap narrower than twice the carrier's reach, about 356 e, but wider than its hull is now closed to a crewed carrier. Before, it could pass if no turn was asked. No shipped level has such a gap where a carrier sails. This is assumed from the code, not measured.

#### R2-N2 (Note): a helm steered at a point behind the planet stops against it and does not slide round

In probe D, Västra aimed at (4400, 2300) stopped at (2617.1, 2108.7), 398 e from the planet's centre, and stayed there until the helm turned. A person must steer round the planet. That is the helm as built, and it was the same before the fix. Whether it feels heavy is for the human check.

### Round 1's notes

- **N1** (Strid alone gives the carriers to slots 1 and 2), **N4** (own classes judged by size) and **N5** (wormholes and worn walls in player missions): unchanged. Nothing in the diff touches them.
- **N2** (bots die against the carriers): in a team mode, bots now attack a crewed carrier's turrets and core (`0117` addendum). That may change how often they fly into a crewed carrier. I did not measure it; uncrewed carriers are left alone as before.
- **N3:** unchanged, but see R2-N1.

### What I cannot judge, round 2

Whether a carrier that stops 178 e from the edge and turns 8°/s in place feels free or heavy to the person at the helm. That is for the W9b human check.
