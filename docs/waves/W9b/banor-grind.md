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

## Round 3

Reviewer: the same, on 2026-12-18, in a detached worktree at `65975c2f` (the gate's round-2 fixes: the helm slides, the bots stand off, the side thrusters' bounds). I read `git show 65975c2f` for `MotherShips`, `CrewedMotherShipTest`, `DuelBot` and `0117`'s "Second round", and `docs/waves/W9b/spelprov.md` as it stands. The machine was loaded (load average 40–120), so I ran no `check`: only the targeted tests, my probes and two planted faults.

### Verdict, round 3

**No Hinder. Two Brister (R3-B1, R3-B2), three Notes.** Round 2's R2-B1 is closed. Every shipped mission is still won by its script.

- **R3-B1:** the playtest protocol does not ask the person at the helm to try the slide, and it describes the bots' attack as it was before `65975c2f`.
- **R3-B2:** two crewed carriers can hold each other so that neither helm, alone, can move or turn. This is older than `65975c2f`.

### What changed under `assets/`

Nothing. `git diff --name-only 2bb08ee9 65975c2f -- assets` is empty. `spelprov.md` is also unchanged since `4e4166c4`.

### What I ran

| Run | Result |
|---|---|
| `:sim:test` `CrewedMotherShipTest`; `:format:test` `ShipBoundsFormatTest`; `:ai:test` `CrewedMotherShipBotsTest`, `TeamBotsTest`; `:client-core:test` `ShippedMissionsTest`, `ShippedLevelsTest`, `TeamLevelsTest`, `CrewedMotherShipGameTest`, `BelagringenTest` | 15, 3, 3, 11, 7, 5, 2, 3, 7 tests, 0 failures (19:57 UTC) |
| Plant 1: the room rule off (`keepRoom` always false, `MotherShips.java:581`), with `CrewedMotherShipTest` | caught, see R2-B1 below |
| Plant 2: no slide (the branch at `MotherShips.java:589` never taken), with `CrewedMotherShipTest` | caught |
| Probe A: each carrier driven into each corner on 3 lines, then given each of 6 controls | R2-B1 closed |
| Probe B: each carrier against each edge, head on and then leaning in by 2°–85°, both ways | the slide works |
| Probe C: each carrier steered at the planet, then at 6 points behind it or past it | R3-N3 |
| Probe D: both carriers crewed, random helm for about 25 min, 3 seeds | no overlap, always room to turn |
| Probe E: one carrier pressed by the other against a corner, an edge and in the open; head-on rams (24 seeds) and chases (24 seeds) | R3-B2, R3-N2 |
| Probe E's lock cases with `MotherShips.java` of `4e4166c4` (before the slide), then restored | R3-B2 is older |
| Probe F: the protocol's part 6, played with bots | R3-N1 |

**How the probes were run.** They were one scratch test class in `ai/src/test`, deleted afterwards. They loaded `assets/levels/moderskeppen.json`, the computer's classes and weapons as `TeamMatches` gives them, and crews as `Crews.of` seats them (`Crew(0, 0, 2)`, and `Crew(1, 1, 3)` for Östra where both carriers were crewed). Every step, they checked every standing part of each carrier against:

- the field's edge;
- the planet (radius 220);
- the other carrier's standing parts.

They also checked each crewed carrier's centre against its reach (178 e) from the edge and from the planet's rim. Both plants and the swapped file were reverted, and `git status` is clean.

### R2-B1: closed

**The test now catches the bug in the case the gate found.** `CrewedMotherShipTest.theGamesCarrierDrivenIntoACornerAtAnAngleKeepsItsRoomAndGetsOut` (`sim/.../CrewedMotherShipTest.java:599`) drives the shipped `enemy-carrier` on Västra's 24.4° line into the north-east corner of a 6000 × 4000 field that has Moderskeppen's planet. It checks that the centre keeps the carrier's reach from every edge, the whole time.

- **Plant 1** (room rule off) fails it at "driven in, it keeps its room to turn from the edge: … x=5608.519…, y=3822.054…". `atTheHelmTheShipSlidesAlongAWallOrTheEdgeItLeansToward` (`:672`) also fails, at "its room kept from the wall: 46.93…".
- **Plant 2** (no slide) fails the same two tests, at "along the wall, leaning 10.0: 5.6E-4 e" and "it slid along the edge into the corner: … x=5608.40…".

These are the messages `0117`'s "Second round" reports. In round 2, the room rule could be removed without any test failing; now its removal fails two.

**On the shipped level (probe A, checked).** I drove each carrier into each of the four corners on three lines:

- straight from its start;
- along the long edge, through a point 2000 e out and 300 e in;
- along the short edge, through a point 1500 e out and 300 e in.

That is 24 drive-ins. Each ended with the centre at exactly 178.0 e from both edges, nose at the corner, e.g. (5822.0, 3822.0) at 45°. In round 2 the carrier stopped at (5610.2, 3822.0); now it slides along the edge into the corner. From there, each of six controls was given for 90 s (144 runs):

| Control | Result, in every corner, on every line, for both carriers |
|---|---|
| point at the middle, full throttle | 1930.4 e out, turned 169.6° |
| full turn right or left, full throttle | 437.7 e out, turned 180° |
| full turn, no throttle | turned 180° where it stood |
| point out along the long edge, or along the short edge | 1956.8 e out |

In no step did a part overlap the edge, the planet or the other carrier. No crewed centre came nearer the edge than its reach. The level is an exact half-turn mirror, and the two carriers' rows agree to the tenth.

### What else I checked of the slide on Moderskeppen

- **Edges (probe B).** Each carrier was driven head on at each edge and stopped with its centre 178.0 e from it. It was then steered along the edge, leaning in, for 20 s at each angle, alternately one way and the other. Over the eight runs (two carriers × four edges) it slid:
  - 228–347 e at 2°;
  - 173–203 e at 10°;
  - 137–202 e at 30°;
  - 83–139 e at 60°;
  - 28–53 e at 85°.

  The first leg of each pair includes the turn onto the heading. At 85° the slide is about the 2.2 e/s that 25 e/s × cos 85° gives. Pointed at the middle afterwards, it went 1119–1328 e in 60 s. There was no overlap.
- **Random helm (probe D).** Both carriers were crewed, for 1520–1526 s per seed (51 cycles over three seeds). Each cycle had three phases:
  - a random target for 20–80 s: a corner, an edge point, the planet, the other carrier or anywhere;
  - a 10 s turn in place, the two turning opposite ways;
  - 30 s toward home.

  Every turn in place reached the full 80° (8°/s). Each carrier more than 400 e from home moved at least 353 e toward it. No part overlapped anything in any step.

### Missions

Every mission is still won: `ShippedMissionsTest` (7) and `BelagringenTest` (7) passed. Neither change in `65975c2f` can reach a mission:

- the slide needs a person at the helm (`steered`, `MotherShips.java:581–589`);
- the stand-off needs a bot attacking a crewed mother ship.

No mission, level or campaign file changed.

### Findings, round 3

#### R3-B1 (Brist): the protocol does not have the helm try the slide, and describes the bots' attack as before the fix

**What.** `spelprov.md` part 6 was last changed at `4e4166c4`, before `65975c2f`.

- **The slide is not in the protocol.** Step 3's "The helm and the edges" (`spelprov.md:245`) describes round 1's fix. A carrier "stops where it still has that room … Turned away, it turns where it stands and flies off", and the only step is "full throttle into a corner, then turn and fly out". Nothing says that a carrier steered at an angle to the edge, or past the planet, now slides along it (probes A–C). Nothing asks the helm to try it. The box (`:253`) asks about "out of a corner" and "stops short of the edge", not about the slide.
- **`0117` hands this to the playtest anyway.** Its "Not checked" says: "How the slide along a wall feels at the helm, and whether a carrier that follows a wall or slides round the planet does what a person means. That is the W9b human check."
- **The bots' text is out of date.**
  - Part 6's intro (`:232`) and decision F11 (`:351`) say a bot attacks the turrets "then its core". Since `65975c2f` it attacks the turrets, then the shield generators, then the core, and it fires from outside the carrier's reach (`0117`, Q11).
  - The intro quotes first harm at 8.7 s. In the protocol's own seating, my probe F saw 15.3–15.9 s at medium.
  - Nothing tells the players how fast an idle crew loses Västra, or what that scores (R3-N1).

**Why it matters.** The playtest is the only check of how the slide feels, and `0117` defers that question to it. Without a step and a field in the box, the slide may go untried. The person may also judge the bots against a description that no longer holds. Round 1's B2 (no route to try wormholes) was the same kind of gap.

**What would mend it.** In part 6 step 3, add one try: steer along the north edge leaning into it, then steer past the planet, and see that the ship follows. Add a field to the box ("slides along the edge and round the planet as meant: …"). Update the intro and F11 to `0117`'s Q11 wording, with the break-up time and what it scores.

#### R3-B2 (Brist): two crewed carriers can hold each other so that neither helm, alone, can move or turn

**What.** Probe E. Västra was driven toward (1600, 3000), and Östra's helm was then pointed at Västra's centre until it stopped against it. After that:

- Västra's helm gave a full left turn with throttle for 60 s while Östra kept pressing, then for 60 s with Östra idle.
- The two came to rest at V (2107.1, 2604.9), heading 45.9°, and Ö (2060.2, 2832.3), heading −110.7°. Their centres were 232.2 e apart, with parts touching (0.000 e clear) but not overlapping.
- From there, Östra pointed home for 60 s: it moved 0.0 e and turned 0.0°.
- Each helm alone then tried each of seven controls for 30 s, Västra first: point at the middle, a full turn either way with and without throttle, point home, point at its own side. All 14 moved it 0.0 e and turned it 0.0°.
- Both helms pointing at the middle together freed them: Västra went 511.5 e.

I did not try the other joint controls at `65975c2f`.

**It is older than `65975c2f`.** I ran the same probe with `MotherShips.java` of `4e4166c4` (round 2's code, before the slide).

- The case near the south edge (Västra to (3000, 0), then pressed) ended at V (3229.6, 339.8), Ö (3036.5, 465.7).
- There, all 49 pairs of the seven controls, both helms at once, 30 s each, moved Västra at most 2.7 e and turned it at most 0.7°. No pair freed them.
- At `65975c2f` the same case is no longer held: Västra got out alone, with a left turn and throttle (284.6 e, 180°).
- The open-field case above was held at `65975c2f` but not with the older code, where a left turn and throttle freed Västra.

So `65975c2f` moved the lock rather than removing it. My round-2 probe C (two carriers meeting head on, then turning) did not find it.

**How often.** It needs two crewed carriers in contact side on, one turning against the other.

- In 24 head-on rams (each helm pointed at the other's centre for 90 s), there was no lock. Each helm alone got away by pointing home.
- In 24 chases (Östra pointed at Västra while Västra turned with throttle), there was no lock of both. Once (seed 10), Västra was held through all six of its controls while Östra could leave (R3-N2).

**Where.** `MotherShips.move` (`:581–600`) keeps a helm's room to turn only from things that stand still. "It keeps … as far from the other carrier's parts" (`0117`) holds for the carrier that moves. The other carrier can still come into its room from outside. Once each is inside the other's room, every step that `slides`, the turn in place and `getsAway` try for one carrier is refused by the other carrier's parts. I read this from the code and the probe, and did not trace it step by step.

**Why it matters.** Moderskeppen is described as "Två lag med var sitt moderskepp", and people on both teams crew both ships. That is the protocol's optional step 5 (F8), and the level's main use with four people. Two helms locked side on have nothing their controls can do, unless both happen to choose a freeing control at the same time. Whether the gunners' fire at point blank breaks the lock by destroying parts, I did not measure. In step 5 there are no gunners. It does not lock a mission, and a match still ends by its time or points, so it is a Brist and not a Hinder.

**What would mend it.** This is for the builder. Possibilities:

- give a carrier that is held by another carrier's parts a step straight away from them;
- treat a moving carrier's parts like the field's edge when the other keeps its room;
- or let the customer accept it, as part of F8.

A test would press one crewed carrier against another at an angle, then check that one helm alone gets out.

#### R3-N1 (Note): in the protocol's part 6, two bots break an idle Västra in about 40 s, which is 2 of the 3 points

**Measured (probe F).** The setup was part 6's:

- Strid on Moderskeppen under Modern, first to 3 points, with 300 s as the probe's time limit;
- Västra's helm and guns in seats 1 and 3;
- team 1: the game's bots Bruno and Dag in seats 2 and 4;
- every launched fighter flown by the computer's pilot, as `GameMatch` does.

Seeds 1–4 at each level:

| | First harm (s) | Västra broken up (s) | Score at the break-up |
|---|---|---|---|
| medium, idle crew | 15.3–15.9 | 37.4–41.8 | 0–2 |
| hard, idle crew | 10.4–12.5 | 27.4–32.4 | 0–2 |
| medium, scripted gunner | 15.3–15.9 | 37.4–42.3 | 0–2 |
| hard, scripted gunner | 10.4–12.5 | 27.4–32.5 | 0–2 |

The scripted gunner aimed at the nearest bot within 700 e, leading it at 450 e/s, with fire held. It killed no bot in 8 matches, so it tells nothing about a person at the guns. No bot died against the carrier (round 1's N2, now 0). These times agree with `0117`'s 30–48 s (medium) and 26–32 s (hard).

**As a level critic.** Nothing in the level's geometry or gravity changes:

- it is still exactly mirrored;
- the planet still stands between the carriers;
- the carriers start beyond its pull.

What changes is the match:

- Breaking up the carrier scores a point for each crew member (F4). Under the protocol's "först till 3 poäng", that is 2 of the 3 points, about 40 s after the start at medium, unless the crew fights the bots off.
- In part 6's seating, team 0's only ways to score are Västra's turrets and fighters, since both its people are aboard.
- Östra is the computer's, and team 0 has no bot, so nothing attacks it.

So the level now plays as "hold the carrier against two bots for its first minute". Whether that is too soon is question 1 e and F11 (`0117` Q11); whether a carrier should be worth two points is F4. The protocol already offers `Tid` `5 min`. I cannot judge whether that, or a crew that fights, makes it a match.

#### R3-N2 (Note): a crewed carrier can pin the other against a corner or in the open while it stays

In probe E, Östra was driven at Västra while Västra stood in the north-east corner, (5822.0, 3822.0). It stopped with centres 354.0 e apart.

- While Östra stood there (idle), Västra moved 0.0 e and turned 0.0° in 60 s with each of four controls.
- Once Östra's helm drove off (1054–1138 e), Västra got out with every control: 1171 e pointing at the middle, 367–375 e with a full turn and throttle, and 180° in place.
- The south-west corner gave the same.
- In the open, chase seed 10 held Västra through six controls while Östra was free to leave.

So the pin lasts only as long as the other helm keeps its ship there. That is a tactic, not a lock, but the pinned helm can do nothing until then. For the playtest (F8).

#### R3-N3 (Note): round 2's R2-N2, updated: the helm now slides round the planet, slowly when steered nearly through it

Probe C. Steered at the planet's centre, each carrier stopped 398.0 e from it, as before. Then it was steered at points behind or past the planet for 120 s each:

| Steered at | Result |
|---|---|
| straight behind (the other carrier's start line) | did not move (0.0–0.1 e). That is R2-N2 as before, and expected head on. |
| 300 e off that line | slid round the planet's room circle, slowly: 172.6–260.5 e in 120 s, still against it at the end |
| 800 e off that line, or past the planet's side | 5 of 6 went round and on: 1588–2118 e, ending 157–271 e from the target. Once, Västra steered at (3300, 800), it went only 445 e and ended 975 e short, at (2768.9, 1617.3), 447 e from the planet's centre, clear of it and heading at the target. I did not find out why it was slow. |

From each end point, it got 1131–2203 e toward home in 90 s. No part overlapped the planet. A person must still steer round the planet when aiming nearly through it. Whether the slow slide does what a person means is for the playtest (R3-B1).

### Round 2's notes

- **R2-N1** (the carrier keeps its reach): unchanged. With the slide it now ends in the corner's room, (178, 178) and its mirrors, rather than short of it.
- **R2-N2:** see R3-N3.
- Round 1's **N1, N3, N4, N5:** unchanged.
- **N2:** no crashes in my 16 matches (R3-N1).

### What I could not verify, round 3

- **Feel.** How the slide, the corner and the pin feel at the helm, and whether a match against the bots is fun at about 40 s to lose the carrier. That is the W9b playtest.
- **A real gunner.** My scripted gunner hit nothing. Whether two people can hold Västra against two bots, I cannot say.
- **The lock, further.** The other 48 joint controls at `65975c2f` in R3-B2's open-field lock. Whether the gunners' point-blank fire breaks such a lock. How the turrets behave on a carrier crewed by a helm alone (step 5).
- **Larger runs.** I did not run `check`, the slow tests, the soak or the balance series. For those I rely on `0117`'s "Second round".

## Round 4

Reviewer: the same, on 2026-12-18/19, in a detached worktree at `e0312b79` (round 3's fixes: `MotherShips.drawsApart`, and the bots keeping clear of every crewed mother ship's parts). I read `git show e0312b79` and `f692d493` for `MotherShips`, `DuelBot` and `CrewedMotherShipTest`, and `0117`'s "Third round". I measured rather than took the ADR's word. The machine was loaded (load average 14–28), so I ran no `check`: only the targeted tests, one plant and my probes.

### Verdict, round 4

**No Hinder. Two Brister (R4-B1, R4-B2), four Notes.** R3-B2 is closed. R3-B1 and R3-N3 are closed, R3-N2 is narrowed, and R3-N1 stands. Every shipped mission is still won by its script.

- **R4-B1:** a crewed carrier can end up wedged against the planet on its own, where neither helm, alone or together, can move it. This is older than `e0312b79`. It came up in my probes of the fix because carriers now stay in contact and keep moving.
- **R4-B2:** the playtest protocol has no step and no box field for the new step apart. `0117` hands its feel to the human check.

### What changed under `assets/`

Nothing. `git diff --stat 65975c2f e0312b79 -- assets` is empty. `spelprov.md` changed in `f692d493` (see R3-B1 below).

### What I ran

| Run | Result |
|---|---|
| `:sim:test` `CrewedMotherShipTest`; `:format:test` `ShipBoundsFormatTest`; `:ai:test` `CrewedMotherShipBotsTest`, `TeamBotsTest`; `:client-core:test` `BelagringenTest`, `CrewedMotherShipGameTest`, `ShippedLevelsTest`, `ShippedMissionsTest`, `TeamLevelsTest` | 18, 3, 4, 11, 7, 3, 5, 7, 2 tests, 0 failures (23:03 UTC) |
| Plant: `drawsApart` always returns false (`MotherShips.java:647`), with `CrewedMotherShipTest` | caught by `twoCarriersAtTheHelmHeldSideOnByEachOtherGetApartByEitherHelmAlone`: "Västra turning right with throttle went 0.025 e" |
| Probe A: R3-B2's resting poses placed on the shipped level, 7 controls × 2 helms × 30 s | closed, see below |
| Probe B: R3-B2's procedure driven, 12 targets × 2 turn senses × 2 press times (48 drives) | no lock of both; 4 edge pins (R3-N2) |
| Probe C: 24 head-on rams and 24 chases, from random starts | no lock of both; 1 planet pin (R3-N2) |
| Probe D: Västra driven into the north-east, south-west and north-west corners and onto the north edge, Östra pressed onto it; Västra's 7 controls with Östra idle and with Östra pressing | R3-N2 |
| Probe E: the step apart and the pressing helm, from R3-B2's poses | R4-N1, R4-N2 |
| Probe F: both helms at random for 1500 s × 3 seeds, a third of the time pressing at the other carrier; each 10 s stall evaluated | no lock of both; R4-B1 |
| Probe F again, and the trace G, with `MotherShips.java` of `f692d493` (before `drawsApart`), then restored | lock of both in seed 1; R4-B1 is older |
| Probe H: from four pins and R4-B1's wedge (replayed), the pinner drives off; the held helm's 4 controls × 60 s | R3-N2, R4-B1 |
| Probe I: R3-N3 again, each carrier at the planet and then at 7 points past or behind it | R3-N3 closed |
| Trace J: probe F, seed 3, ticks 85 000–106 320, how Östra came to the planet | R4-B1 |

**How the probes were run.** They were one scratch test class in `ai/src/test`, deleted afterwards.

- They loaded `assets/levels/moderskeppen.json`. Where a pose was placed, the two `motherShips` entries were rewritten in the file's text.
- They used the computer's classes and weapons as `TeamMatches` gives them. Both carriers were crewed, with `Crew(0, 0, 2)` and `Crew(1, 1, 3)`. The gunners and launched fighters were idle.
- Every step, they checked every standing part of each carrier against the field's edge, the planet (radius 220) and the other carrier's standing parts. They also recorded each carrier's speed.
- The seven controls are R3-B2's: point at the middle with throttle; a full turn either way, with and without throttle; point home; point at its own side.
- "Held" means it moved less than 5 e and turned less than 5° in 30 s.

Over about 13 million steps (30 hours of play), no part ever overlapped the edge, the planet or the other carrier from a reachable pose, and no carrier's speed exceeded 25.000 e/s. The plant and the swapped file were reverted, the probe deleted, and `git status` is clean.

### R3-B2: closed

**The lock I found.** Placed at `0117`'s poses on the shipped level, both carriers idle, each helm alone got out. These are the poses I reported, with Östra's to two decimals: V (2107.1, 2604.9, 45.9°), Ö (2060.17, 2832.34, −110.7°). For each control, the figures are how far it went, how far it turned, and the gap at the end:

- **Västra:**
  - point at the middle: 612.4 e, 81.4°, 503.7 e;
  - full turn with throttle: 387.7 e and 180°, or 225.3 e and 155.3°;
  - full turn without throttle: 103.3 e and 158.3°, or 126.6 e and 159.4°;
  - point home: 404.5 e, 180°;
  - point at its own side: 226.1 e, 134.1°.
- **Östra:** 72.5–361.8 e and 74.3–180° for every control.

That is `0117`'s table to the tenth. (At the poses rounded as I reported them, to one decimal, the carriers overlap by 0.009 e. See R4-N4.)

**Locks reached by driving.**

| Probe | Runs | Both held | One held, the other free |
|---|---|---|---|
| B: R3-B2's procedure | 48 | 0 | 4, all against the north or south edge (R3-N2) |
| C: rams | 24 | 0 | 0 |
| C: chases | 24 (5 ended in contact) | 0 | 1, against the planet (R3-N2) |
| F: random helms, 3 × 1500 s | 6 stalls evaluated | 0 | 2 against the planet (R3-N2), and R4-B1 |

**The same script before the fix (checked).** With `f692d493`'s `MotherShips.java`, probe F's seed 1 locked both carriers at V (1799.45, 1885.14), Ö (1675.45, 1688.11), near Västra's start, from tick 159 720 (1331 s) to the end. All 7 controls of either helm moved it 0.0 e. With `e0312b79`, the same seeds have no such lock. So the fix removes locks reached by driving, not only the one I placed.

**What the test covers.** The plant shows that the new test needs `drawsApart`. As `0117` says, it does not show that the sum of directions is needed rather than the nearest contact alone. I did not search for a part wedged between three others.

### What the fix brings on Moderskeppen

- **Pushing through.** None seen. `drawsApart` takes its step only where the carrier fits (`MotherShips.java:691`), and keeps its room when it has it. No step of any probe put a part into the edge, the planet or the other carrier.
- **Sideways while the helm only turns.** From R3-B2's poses, a full turn without throttle for 30 s moved each carrier 72–127 e. The top speed was 8.5–8.7 e/s, about a third of top speed. In the corners (probe D) it moved 0–2.4 e. I saw no carrier near top speed sideways because of the step apart. `0117` says "up to its top speed", which is what the code allows. See R4-N1.
- **Jitter.** A helm pointed at the other carrier's centre presses, draws apart, and presses again. See R4-N2.
- **Abuse.** See R4-N3.

### R3-B1: closed

At `f692d493`, `spelprov.md` part 6 has what R3-B1 asked for:

- step 3 has the slide ("Driven at an edge, a wall or the planet at a slant, it slides along it … Try it once: full throttle into an edge at a slant, follow it into a corner");
- the box has "the slide along an edge, as meant";
- the intro and F11 have `0117`'s Q11 wording, with 30–48 s (medium) and 26–32 s (hard) to break Västra up;
- "the other team scores a point for each of you" stays.

The step apart came after this; see R4-B2.

### R3-N3: closed

Each carrier, steered at the planet's centre, stopped 398.0 e from it, as before. It was then steered for 120 s at each of seven points:

- straight behind the planet, on the other carrier's start line;
- 300 e and 800 e off that line, either side;
- (3300, 800) and (2700, 3200).

It went 1225–2164 e every time, and ended 216–358 e short of the point. Some points lie at or near the other carrier, which stood at its start. The two carriers' rows mirror each other.

In round 3, straight behind gave 0.0–0.1 e. Västra's slow run toward (3300, 800) gave 445 e. Now that run is 1599.8 e, ending 249 e short. `f692d493`'s slide on slanted faces mends this.

### R3-N2: narrowed, stands

A carrier pinned by the other against an edge, a corner or the planet:

- **North-east corner** (probe D, the same case as round 3). Pinned by Östra, now idle, Västra gets out with every throttle control: 358–431 e and 135–180°. In round 3 it moved 0.0 e.
- **South-west and north-west corners.** Västra moved 11–58 e and turned 24–115° in 30 s, but stayed against Östra (gap 0.00–0.44 e).
- **Edges** (probe B, 4 cases). Västra stood 98.8 e and 105.1 e from the south and north edges, inside its own room. All 7 controls moved it 0.0 e.
- **Planet** (probe C chase 1, probe F). The held carrier was 300.8–356.7 e from the planet's centre. In two of the three cases, all 7 controls moved it 0.0 e. In the third (356.7 e), 4 of the 7 did.

In every case where the pinner then drove off (probe H: the south edge and three planet pins, each way), the held carrier got out with every control tried: 122.8–1095.8 e and 102.7–180°. It needs the other helm to move off, as `0117` says. So it is still a tactic, not a lock, and a note for the playtest (F8). R4-B1 is the exception.

### R3-N1: stands

I did not measure it again. `CrewedMotherShipBotsTest` passes, so the bots still hurt Västra within its 30 s. `0117` reports that the bots' change touches only crewed mother ships. So the times of an idle crew may have moved, and I have not checked them.

### Missions

Every mission is still won: `ShippedMissionsTest` (7) and `BelagringenTest` (7) passed. By reading:

- `drawsApart` acts only for a steered carrier (`MotherShips.java:586`, `:602–604`). Belägringen's Härskaren follows its path and has no helm.
- `DuelBot`'s new check skips mother ships no one crews (`DuelBot.java:1302–1308`). No mission crews one.

No mission, level or campaign file changed.

### Findings, round 4

#### R4-B1 (Brist): a carrier can be wedged against the planet alone, where no helm can move it

**What (probes F, H, trace J).**

- **When.** In probe F, seed 3, both carriers crewed, Östra came to rest at tick 101 760 (848 s). Its centre was 300.22 e from the planet's centre, heading 197.3°. Two parts that stick out on its starboard side were against the planet: the hangar (−40, −66, radius 18) and the fore starboard turret (75, −82, radius 10). I computed both gaps from its pose as within 0.1 e. It stayed there to the end of the trace (tick 106 320), while Västra moved 104–410 e away.
- **From there (replayed).** Västra drove off, either way. Then Östra's helm tried four controls for 60 s each: point at the middle, a full turn with throttle either way, point at its own side. Each moved it 0.0 e and turned it 0.0°.
- **Placed at that pose,** with Västra 104 e away, all 7 controls moved Östra 0.0 e.
- **Who can free it.** The other carrier was not touching it, so nothing either helm can do frees it, alone or together. I did not try shooting its parts off.

**How it gets there.**

1. **Losing the room rule.** Whether a carrier keeps its room to turn (`keepRoom`, `MotherShips.java:587`) is judged by `roomToTurn` → `clear` (`:878`, `:900`). `clear` also counts the other mother ship's parts (`:921–922`). So while the other carrier's parts lie within a carrier's 178 e turning circle, it has "no room" and keeps none. Not from the planet, and not from the edge either.
2. **Getting in.** The two carriers, pressed together, then move one of them inside the planet's room circle. Trace J: from 398 e Östra came to 305 e from the planet's centre. Of that 113 e:
   - 78.6 e came in turned steps while touching Västra;
   - 16.0 e came in unturned steps while touching (the step apart, or going on along the nose);
   - 18.8 e came out of contact.
3. **Wedging.** Inside that circle it has no room, so it keeps none even alone. It drives on until two of its parts touch the convex planet. Then:
   - each move along its nose or tail, and each turn, drives one of the two contacts in;
   - no rule gives a step straight away from a body or the edge. `drawsApart` looks only at other mother ships.

**It is older than `e0312b79` (checked).** Before `drawsApart`, the same script (probe G, with `f692d493`'s `MotherShips.java`) also took carriers inside the planet's room circle: down to 335.8, 336.5 and 347.1 e from its centre. A carrier pressed against an edge also comes inside its room (probe B: 98.8 e from the south edge). The lone wedge itself I saw only with `e0312b79`, once in 4500 s of random helms. The fix lets carriers stay in contact and keep moving where before they locked, so they get there more often. I did not trace it in the older code.

**Why it matters.** It is the same harm as R3-B2, but worse: the helm is out of the match for good, and no control of either helm frees it. It needs both carriers crewed and pressed together near the planet. That is the protocol's optional step 5 (F8), and the level's main use with four people. It does not lock a mission, and the match still ends by its time or points, so it is a Brist.

**What would mend it.** This is for the builder. Possibilities:

- judge `keepRoom` against what stands still only (the edge, walls, bodies), not against the other mother ship. Then a carrier pressed by another never comes inside the planet's or the edge's room;
- or give a carrier without room a step straight away from a body or the edge that holds it, as `drawsApart` does for mother ships;
- in either case, a test that presses one crewed carrier with the other toward the planet, then checks that its centre stays at least its reach from the planet's rim and that its helm alone gets away.

#### R4-B2 (Brist): the protocol has no step for the step apart

**What.** `0117`'s "Third round", "Not checked", says of the step apart: "the carrier moves sideways, up to its top speed, while the helm asks for a turn. That is for the W9b human check." `spelprov.md` was last checked against `9b09345a`, before `e0312b79`, and has nothing on it:

- part 6, step 5 (F8, both carriers crewed) does not ask the two helms to meet;
- the box asks nothing about it;
- "What you need" asks for `9b09345a` or later, which may lack the fix.

**Why it matters.** The same as R3-B1. The playtest is the only check of how it feels, and without a step it will likely go untried. It also bears on R3-N2, R4-B1 and F8.

**What would mend it.** Ask for `e0312b79` or later. Add to step 5: drive the two carriers side on into each other, then turn each away in turn. Add a box field: "two carriers side on: each got away alone (yes / no), the sideways step: …".

#### R4-N1 (Note): the step apart moves a carrier sideways while its helm asks only to turn

From R3-B2's poses, a turn without throttle for 30 s moved Västra 103–127 e and Östra 72–109 e. The speed peaked at 8.5–8.7 e/s. The distance builds in steps: the carrier turns until it touches, draws apart, and turns again. This is as `0117` describes. Whether it reads as the ship being pushed or as the helm doing it, I cannot judge. For the playtest (R4-B2).

#### R4-N2 (Note): a helm pressing at the other carrier shivers, too little to see in its position

Probe E: one helm pointed at the other carrier's centre for 60 s, the other idle.

- Its motion along the line between them reversed 1135 times (Västra pressing) and 1496 times (Östra pressing).
- After 40 s the gap stayed within 0–0.0006 e.
- Its heading reversed 59 and 612 times. One step's turn is at most 8°/s ÷ 120, that is 0.067°, or about 0.2 e at the bow. That is from the code; I did not measure the amplitude.

I cannot tell whether that shows on screen.

#### R4-N3 (Note): a helm in contact can step sideways at once

A carrier touching the other one can move away without turning first, at up to the 8.7 e/s seen. A turn of 180° otherwise takes 22.5 s. Bots never touch a carrier (`DuelBot`'s new check), so this is no escape from them. It is a small escape from the other crew's point-blank turrets. I did not measure how much it helps.

#### R4-N4 (Note): two mother ships placed overlapping are accepted, and freeze at the helm

At R3-B2's poses as I rounded them, the carriers overlap by 0.009 e. `Simulations.create` accepted the match, and all 14 controls moved each carrier 0.0 e for 30 s. A mother ship placed inside the planet is refused ("inside the body 'mitten'"), but two overlapping mother ships are not. No shipped level does this, and I did not run the editor's validator on such a level. For a level built by a player.

### Round 3's notes

- **R3-N1:** stands, not measured again.
- **R3-N2:** narrowed, stands (above).
- **R3-N3:** closed.
- **R2-N1:** unchanged.
- Round 1's **N1, N3, N4, N5:** unchanged.

### What I could not verify, round 4

- **Feel.** How the step apart, the shiver of a pressing helm and the pins feel and look at the helm. That is the W9b playtest (R4-B2).
- **R4-B1, further.** How often it happens with people at the helm. Whether shooting off a part frees the carrier. Whether it happens in the older code.
- **Lock shapes I did not search.** A part between three others, or a carrier wedged between the other carrier and a corner of the field.
- **The bots' change.** R3-N1's times with the bots now avoiding every crewed carrier. `0117` reports 51 → 1 contacts. I did not repeat that.
- **Larger runs.** `check`, the slow tests, the soak and the balance series. For those I rely on `0117`'s "Third round".

## Round 5

Reviewer: the same, on 2026-12-19, in a detached worktree at `ee12fb25`. That is round 4's fixes: `332fa502` (the step apart, now from whatever holds a carrier) and `ee12fb25` (the protocol checked against it). I read `git diff e0312b79 ee12fb25`:

- the code: `MotherShips.drawsApart` and `addAway`, `Bodies.addAwayFromPath` and `Walls.addAway`, beside `clear`, `fits` and `roomToTurn`;
- the four new or renamed tests in `CrewedMotherShipTest`;
- `0117`'s "Fourth round";
- `spelprov.md`.

I measured rather than took the ADR's word. The machine was loaded (load average 17–60), so I ran no `check`: only the targeted tests, one swapped file and my probes.

### Verdict, round 5

**No Hinder. No Brist. Two new Notes (R5-N1, R5-N2).** R4-B1 and R4-B2 are closed. R3-N2 stands, with a correction (R5-N1). Every shipped mission is still won by its script, and the level tests pass.

- **R5-N1:** between the planet and the other carrier standing idle against it, a carrier can still be held by every control of its helm, both turn directions included. It gets out once the other helm moves off. The protocol's "try the other way" does not always help.
- **R5-N2:** in the protocol's step 5, the carriers take about a minute to meet. The new "1 min" try comes after that.

### What changed under `assets/`

Nothing. `git diff --stat e0312b79 ee12fb25 -- assets` is empty. `spelprov.md` changed in `ee12fb25` (see R4-B2 below).

### What I ran

| Run | Result |
|---|---|
| `:sim:test` `CrewedMotherShipTest`; `:ai:test` `CrewedMotherShipBotsTest`, `TeamBotsTest`, `MatchDeterminismTest`; `:client-core:test` `BelagringenTest`, `CrewedMotherShipGameTest`, `ShippedLevelsTest`, `ShippedMissionsTest`, `TeamLevelsTest`; `:format:test` `ShipBoundsFormatTest` (up to date: `format` is unchanged since round 4) | 21, 4, 11, 2, 7, 3, 5, 7, 2, 3 tests, 0 failures (11:15–11:25 UTC) |
| `MotherShips.java` of `e0312b79` swapped in, with `CrewedMotherShipTest` | the three new tests fail with `0117`'s messages; see R4-B1 |
| Probe A: R4-B1's pose replayed; Västra at its start, then placed beside Östra at 104, 20, 1 and 0.05 e, at three headings; Östra's 7 controls × 30 s | R4-B1 closed; R5-N1 |
| Probe B: two-contact wedges against 9 kinds of things that stand still, 24 poses each; 5 controls × 30 s from each | none held |
| Probe B again, its first 8 poses of each kind, with `e0312b79`'s `MotherShips.java`, then restored | 10 of 72 held by every control |
| Probe C: the press against the planet, my way: 160 presses, then Västra idle; Östra's 4 turns × 30 s | R5-N1 |
| Probe D: both helms at random, 3 seeds × 1500 s, a third of the time pressing at the other carrier; each 10 s stall evaluated | R5-N1 |
| Probe E: head on at the north edge and into the north-east corner, throttle held 30 s | no shiver |
| Probe F: the protocol's step 5 with the game's bots, 4 seeds, helms idle or driving to meet | R5-N2 |

**How the probes were run.** Probes A–E were one scratch test class in `sim/src/test`, and probe F one in `ai/src/test`, both deleted afterwards.

- **Level and crews.** Probes A, C, D and E read `assets/levels/moderskeppen.json` and rewrote its `motherShips` entries in the text. They added `duel` to its `modes`, so that the match is set up as `CrewedMotherShipTest`'s are. Both carriers were crewed, with `Crew(0, 0, 2)` and `Crew(1, 1, 3)`, and the gunners were idle.
- **The game's carrier.** Probe B placed `assets/data/ships/enemy-carrier.json` on test levels, alone and crewed.
- **The checks, every step.** Each probe checked every standing part against the field's edge, the walls, the bodies, a moon's path, anchored objects and the other carrier. It used its own geometry, not the simulation's. It also checked the speed: at most 25 e/s, and growing by at most 8/120 e/s per step.
- **The controls.** The seven are R3-B2's. The five of probe B are the four turns (right or left, with throttle or without) and "point at the middle with throttle".
- **"Held"** means it moved less than 5 e and turned less than 5° in 30 s.

Over about 9 million steps, no part ever came into what it touched, and no carrier went faster than 25.000 e/s or gained speed faster than its acceleration. The swapped file was restored, the probes deleted, and `git status` shows only this report.

### R4-B1: closed

**The wedge itself (probe A, checked).** I placed Östra at R4-B1's pose, from my own geometry: heading 197.3°, the hangar and the fore starboard turret each 0.01 e from the planet, and its centre at (3091.48, 1714.05), 300.23 e from the planet's centre. Västra stood at its start. Every one of the seven controls freed it, going 98.3–641.1 e and turning 67–180°. That agrees with `0117`'s table where the controls are the same. In round 4, the same pose gave 0.0 e and 0.0° for every control.

**With Västra near (probe A).** Västra was placed on the side away from the planet:

- **104 e off**, as in round 4's trace: Östra got out with all 7 controls at all three headings, going 57–583 e.
- **20 e or 1 e off:** it moved until it met Västra (3.7–79 e), and there it stayed.
- **0.05 e off:** at one heading it was held by all 7 (R5-N1).

**Wedges of every kind (probe B).** For each pose, the carrier was put at a random heading and moved toward the thing until its first part was 0.01 e from it. It was then turned about that part until a second part was 0.01 e from something. That is R4-B1's kind of wedge. The nine kinds:

- Moderskeppen's planet;
- a field corner with a soft edge;
- the north edge of a walled field;
- a 90° corner of two walls;
- a V-shaped notch of 50° in walls;
- the inside and the outside of a moon's path of radius 900, the moon of radius 60;
- the 210 e gap between a planet and the field's edge;
- the 300 e gap between two anchored objects of radius 150.

The moon's path from inside, the gap and the two anchored objects are shapes `0117` lists as not tried.

| | Poses tried | Held by all 5 | Held by some | Least moved / turned, any control |
|---|---|---|---|---|
| `ee12fb25` | 213 (3 refused by the check, see below) | 0 | 0 | 16.3 e / 2° (pointing at the middle, which went 30 e or more) |
| `e0312b79`'s `MotherShips.java`, the first 8 of each kind | 72 | 10 (planet 3, outside the moon's path 3, a soft corner, two walls, inside the moon's path, the gap) | 9 | 0.01 e / 0° |

Every pose lay without its room to turn. With `ee12fb25`, each turn with throttle took the carrier 38–471 e and turned it 21–180°. Each turn without throttle took it 16–110 e (median 42 e) and turned it 21–180° (median 180°). "Point at the middle" took it 30–711 e. The three refusals were poses whose heading came within 0.000001° of 0°, which the level check refuses ("must be 0, or at least 0.000001 either way"). They have nothing to do with the fix.

**The tests (checked).** With `e0312b79`'s `MotherShips.java`:

- `aCarrierWedgedAgainstThePlanetGetsAwayByItsHelmAlone` fails at "… moved it 0.056111111111413335 e and turned it 0.0 deg";
- `aCarrierPressedAgainstThePlanetByTheOtherGetsAwayByItsHelmAloneOnceTheOtherIsIdle` fails at "… moved it 0.0 e … from 357.67233778774795 e from the planet's centre";
- `aCarrierWedgedInACornerOrAgainstAPathOrAnAnchoredObjectGetsAwayByItsHelmAlone` fails at "a soft field's corner, … moved it 0.013888888888998419 e".

These are `0117`'s messages. I did not repeat the ADR's five plants, one for each kind of thing.

**Driven (probes C, D).** No carrier was left held by every control once the other carrier was away from it:

- in 160 presses against the planet;
- in 4500 s of random helms, which took carriers to within 304.0 e of the planet's centre.

In round 4, probe D's seed 3 wedged Östra alone. What is left is the pin by the other carrier (R5-N1).

**By reading.** The step apart now sums a direction for each part and each thing that touches it. That is the field's bounds, each wall edge, each body (as it will be after the step, or its path), and each anchored object other than its own parts. Those are the same things `clear` keeps its parts from, with the same rule for a body's path (`MotherShips.java:660–684`, `Bodies.java:199–216`, `Walls.java:717–735`). The step is taken only where the carrier then fits, and keeps its room when it has it (`:703`). It is reached only by a carrier at the helm (`:602–604`).

**What the fix does not change.** Head on at the north edge, and into the north-east corner, with throttle held for 30 s, the carrier did not move: under 0.0001 e of motion, speed 0 (probe E). So the step apart does not make a carrier shiver against the edge.

### R4-B2: closed

At `ee12fb25`, `spelprov.md` has what R4-B2 asked for:

- **"What you need"** and the note at the top name `332fa502` or later, and say what each older build lacks;
- **step 3** has "The step away (new in round 4)". It describes the rule and asks "Does it read as the ship working itself free, or as being pushed?", and it warns of the shiver (R4-N2);
- **step 5** has "New in round 4 (1 min)": two carriers driven into each other side on, each helm in turn trying to get away with the other idle, and one pushed against the planet;
- **the box** has "The step away: as meant / pushed / not seen", "two carriers side on, each got away alone", and "off the planet";
- **"Round 4"** at the end lists the changes.

The description agrees with the code (`MotherShips.java:603–604`, `:653–712`). The intro's new sentence on bots that keep clear of crewed mother ships but not of Östra matches `0117`'s third round. Section 12's form has no per-part fields, so it needs no change. Two details are in R5-N1 and R5-N2.

### Missions

Every mission is still won: `ShippedMissionsTest` (7) and `BelagringenTest` (7) passed. By reading, the step apart acts only for a steered carrier, `helm[m] != Crew.NONE` (`MotherShips.java:587`, `:602–604`). Belägringen's Härskaren follows its path, and no mission crews a mother ship. `MatchDeterminismTest` and `CrewedMotherShipTest.aMatchWithoutCrewsSumsAsBeforeThem` pass, so a match without crews plays as before. No mission, level or campaign file changed.

### Findings, round 5

#### R5-N1 (Note): between the planet and the idle other carrier, every control can still hold a carrier, until the other helm moves off

**Measured.**

- **Probe C** pressed Östra against the planet in 160 ways: started 420 e from the planet's centre in 8 directions, side on either way. Västra started 260 e farther out and pointed at Östra's centre. Östra's helm steered 15°, 30°, 45°, 60° or 75° in from along the planet, for 30 s or 50 s. Then Västra went idle, and each of Östra's four turns was tried for 30 s.
  - 62 presses left Östra held by some turns, all at leans of 15° or 30°. Each time it was held by both turns one way and freed by the other, as `0117` says.
  - 3 presses left it held by all four. These were the 135° start leaning 45° and pressed 50 s, and the 45° start leaning 30°, pressed 30 s and 50 s. Östra's centre was 337.1–357.7 e from the planet's, with Västra within 0.001 e.
  - In all 3, once Västra was put back at its start, Östra got out with all 7 controls.
- **Probe D**, seed 1, from 1150 s to 1170 s: Västra was 374.1 e from the planet's centre, with Östra against it and its centre 683 e from the planet. Västra was held by all 7 controls, at each of three checks 10 s apart. Östra stayed free with every control. With Östra placed at its start, Västra got out with every control: 22–425 e and 52–180°.
- **Probe A, at 0.05 e:** R4-B1's pose with Västra 0.05 e off, both heading 197.3°. Östra was held by all 7. Västra's own 7 controls each took it 74–683 e. After each of them, for 30 s, Östra got out with all 7.

**As a level critic.** This is R3-N2's pin, not R4-B1's lock: the other helm's moving off frees it every time. So it is a tactic, and it stays a Note for the playtest (F8). Two texts are a little more hopeful than what I measured:

- `0117`'s fourth round says "In the 144 presses, this rule alone left no carrier held by all four turns". That holds for the builder's presses, not for mine (3 of 160) or for random helms (once in 4500 s).
- Part 6 step 5 says "Turning one way may still hold it while the other carrier stands against it …; try the other way." Sometimes neither way helps until the other helm drives off. A tester who finds that may report it as a fault.

**What would mend it,** if anyone wants to: in step 5, add "if neither way frees it, the other helm drives off". In `0117`, give the held-by-all count as "none in the builder's presses".

#### R5-N2 (Note): in step 5 the carriers take about a minute to meet, and the bots are on them meanwhile

**Measured (probe F).** The setup was step 5's: Strid on Moderskeppen under Modern, seats 1 and 2 people, alone at the helms of Västra and Östra. As `DuelSetup.players` fills `Skepp` `4`, the game's two bots took places 5 and 6, teams 0 and 1, at medium. The time limit was 300 s, and the launched fighters held still. Seeds 1–4:

| Helms | Carriers first touch | A carrier first hurt | Broken up |
|---|---|---|---|
| idle | – | Östra 8.7–10.6 s, Västra 28.8–45.4 s | 78.0–168.6 s in 2 seeds, not in 300 s in 2 |
| both driving to meet north of the planet, then at each other | 59.4 s in 3 seeds; never in seed 2 | Östra 8.5–9.7 s, Västra 35.5–51.7 s | 121.9–227.4 s; Västra not in 300 s in seed 1 |

So the try is possible: the carriers meet at about 60 s and mostly stand for another minute or more. But the "1 min" in step 5 covers only the try, not the minute of driving to meet. Meanwhile parts are being shot off, and an engine lost ends the helm's part. I cannot say how long two people need to bring the carriers side on.

**What would mend it,** if anyone wants to: say "about 3 min" for step 5's new try, or play it with `Skepp` `2` so that no bot comes. I did not check that the setup offers `2`.

### Round 4's notes

- **R4-N1** (the step apart moves a carrier sideways while its helm only turns): stands, and now also off the planet, a wall or the edge. In probe B, a turn without throttle took a carrier without room 16–110 e (median 42 e). It is in the protocol (step 3).
- **R4-N2** (a pressing helm shivers): stands, not measured again. It is in the protocol (step 3). Against the edge and in a corner there is no shiver (probe E).
- **R4-N3** (a helm in contact can step sideways at once): stands.
- **R4-N4** (two mother ships placed overlapping freeze): stands. `0117`'s fourth round says it is not mended, and leaves the check open.
- **R3-N2:** stands, with R5-N1. **R3-N1:** stands, not measured again. **R2-N1** and round 1's **N1, N3, N4, N5:** unchanged.

### What I could not verify, round 5

- **Feel.** How the step away off the planet, a wall or the edge looks at the helm. Whether people find their way out of R5-N1's pin. Whether step 5 fits its time. That is the W9b playtest.
- **The ADR's plants.** I did not repeat the five plants, one for each kind of thing. I swapped back the whole of round 4's `MotherShips.java` instead.
- **Shapes not tried.** Doors, walls that wear, and moving bodies that push into a carrier. Lock shapes with the other carrier and a wall or a corner together.
- **Larger runs.** `check`, the slow tests, the soak and the balance series. By reading, none of them crews a mother ship, so none reaches the changed code. For those I rely on `0117`'s "Fourth round".
