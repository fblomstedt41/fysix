# Flight-lab judge, W9b part C: the shield in directions (FX_R06.11)

Reviewed: commit `9cb87953` on `w9b-c`, against its parent `a724a463` (`w9b`), with `docs/adr/0114`. Written in English at the customer's request.

**Verdict.** The bookkeeping is sound. In every path I found, the shield is the sum of its parts. I measured the largest gap between the two over about 780,000 defender steps in bot matches: 1.1e-13. No part ever went below 0 or above 85. The run is deterministic, and the lab's state sum is unchanged. But the part reaches the gate with one **Hinder** and three **Brister**.

- **Hinder.** The class-balance test fails at this commit and passes at its parent. It is tagged FX_R03.04, runs in `check`, and is W8's proof that every class pair stays within 35–65 %. Scout v defender falls from 40.0 % to 16.3 %.
- **Brist, walls and bodies.** The part that takes a wall's or a body's hit is the one facing the ship's direction of travel, not the one facing the wall. At a 40° approach, 44 % of wall hits go to the wrong part. At 60°, 67 % do. A ship that touches the wall at the start of a step gets its wall damage shared over all four parts, as if it came from no side.
- **Brist, moving targets.** Shots and rams judge the side from the ship's centre at the end of the step, not where it was when it was hit. At 450 e/s, 9 % of cannon hits on a moving defender land on the neighbouring part. At 1500 e/s, 30 % do.
- **Brist, destruction.** Destruction by damage does not empty the shield. A defender killed through a knocked-out part stays destroyed with 255 shield in its other three parts. That holds even with no lives left. The ADR says destruction empties every part.

## How it was checked

- I read the diff. I also read, in context:
  - `Combat`: `beam`, `moveShots`, `hit`, `hurt`, `impact`, `destroy`, `wreck`, `recharge`, `fillWeakestFirst`.
  - `Ships`: `setup`, `equip`, `refill`, `fillShield`, `emptyShield`, `sectorFacing`, `hash`.
  - `Abilities.pulse`, `Waves.step`, and in `World`: `hurtInZones`, `hurtByStars`, `moveShip`, `servePads`, `status`.
  - `ShipCollisions.collide`, `LooseCollisions` (the ship and object impact and its `hurt`), `Mover.contact`, `Respawns.place`, `MotherShips`, and `DuelBot` (fullShield and the dodge checks).
  - The client's `GameScene.shieldParts` and `GameView` HUD line.
  - `DirectionalShieldTest`.
- **Every write to `shield[`.** I grepped all of `sim/src/main`. A player's ship's `shield[i]` is written in exactly four places: `Combat.hurt` (`-= shieldLoss`, line 716), `Combat.recharge` (`+= add`, line 857), `Ships.fillShield` (line 508) and `Ships.emptyShield` (line 516). The other writes are `MotherShips`' own `shield[m]`, and a mother ship cannot have the field (`DataChecks`). Nothing else sets the shield:
  - pads repair only the hull (`World.servePads`);
  - pickups change mass and size;
  - respawn goes through `refill` → `fillShield`;
  - the pulse and `destroy` go through `emptyShield`.
- I made detached scratch worktrees at `9cb87953`, at `a724a463` and a third for probes, all under the scratchpad. All three are removed and pruned (`git worktree remove --force`, `git worktree prune`). Nothing was changed in the main worktree except this file.
- `./gradlew labb` at `9cb87953`: exit 0.
- `./gradlew :ai:slowTest --tests '*ClassBalanceTest.eachPair…NeutralPilot'` at both commits. I also ran it twice at `9cb87953` with a throwaway change: once with the duel bot's `fullShield` line reverted, and once with the defender's `shield` set to 21.25, which is the customer's question 1.
- **Probe 1** (`sim`, throwaway, in the `internal` test package). It used reflection to set velocity and position, and the shipped tuning, rules, defender, fighter and weapons. For each hit I compared the part that lost shield with the part that truly faced the hit:
  - **Walls:** a defender flies into a straight wall at 300, 450 and 1000 e/s. The approach is 0, 20, 40, 60 or 70° from the wall's normal, at 36 headings each. Separately, a ship already touching the wall is pushed into it at 400 e/s.
  - **Shots:** a fighter fires a cannon shot at a defender moving at 0 to 1500 e/s. There are 300 random headings, directions and offsets per speed. The truth is the defender's centre at the moment of contact, solved on its straight path through the step.
  - **Rams:** two defenders meet at 200 to 1500 e/s, 300 random cases per speed. The truth is the direction between the centres at contact.
  - **Destruction:** a laser lands on the defender's front every two seconds until it is destroyed. I read its status at once and again 5 s later.
  - **Balance scenes:** the time for fighters with cannons at 200 e to destroy a defender held in place, with the field on and off, and the same for a damaging zone.
- **Probe 2** (`ai`, throwaway). Two hard bots of the neutral personality play defender against each of the four classes. That is 40 matches: five duel levels, Modern and Classic, 180 s each. Each step it checks every part against the sum, counts steps where a destroyed ship still has shield, and tallies every shield hit by cause, noting whether all four parts lost shield. It then replays three matches and compares the state sums.

## Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: state sum after 120 s | 0x1e14f245d0ef8b0a | 0x1e14f245d0ef8b0a (`0114`) | none |
| Lab: checkpoints where the two runs differ | 0 of 120 | 0 (FX_R04.03) | none |
| Lab exit | 0 | 0 | none |
| Bot matches replayed: same state sum | 3 of 3 | all | none |
| Largest \|shield − sum of parts\|, 776,641 defender steps | 1.1e-13 | 0 up to rounding | none |
| Any part below 0 or above 85 | 0 steps | 0 | none |
| Steps with a destroyed defender holding shield > 0 | 16,340 | 0 (`0114`: "Destruction empties every part") | see B3 |
| Destroyed through the front: status at once and 5 s later, no lives left | shield 255, parts [0, 85, 85, 85] | 0, [0, 0, 0, 0] | see B3 |
| Class balance, neutral pilot, at `a724a463` | every pair in band; scout v defender 40.0 %, fighter v defender 48.8 %, bomber v defender 53.8 % | 35–65 % | none |
| Same at `9cb87953` | **scout v defender 16.3 %** (5–32–3); fighter v defender 40.0 %; bomber v defender 52.5 % | 35–65 % | see H1 |
| Same, with the duel bot's `fullShield` change reverted | **scout v defender 25.0 %**; **bomber v defender 72.5 %** | 35–65 % | H1: the shield itself breaks the band |
| Same, with the defender's shield 21.25 per part (85 in all) | **scout 85.0 %**, **fighter 83.8 %**, **bomber 91.3 %** against the defender | 35–65 % | H1: splitting the shield is far too weak |
| Wall hit, approach 0° (300 / 450 / 1000 e/s) | right part 36 / 36 / 36 of 36 | 36 | none |
| Wall hit, approach 20° / 40° / 60° / 70° (same at every speed) | wrong part 8 / 16 / 24 / 28 of 36 (22 / 44 / 67 / 78 %) | 0 | see B1 |
| Wall hit by a ship touching it at the start of the step, 400 e/s, 4 headings | all four parts lost 40 each | the part facing the wall lost 160 | see B1 |
| Wall hits on a shield in bot matches | 7, of which 2 were shared over all four parts | 0 shared | see B1 |
| Cannon hit on a defender moving at 0 / 200 / 450 / 900 / 1500 e/s: wrong part | 0 / 1.7 / 8.7 / 10.8 / 30.2 % | 0 | see B2 |
| Same: largest angle error | 0 / 8.6 / 19.5 / 38.8 / 77.7° | 0 | see B2 |
| Ram between defenders at 200 / 450 / 900 / 1500 e/s: wrong part | 1.4 / 6.2 / 13.1 / 8.9 % | 0 | see B2 |
| Same: largest angle error | 7.3 / 19.6 / 38.0 / 50.7° | 0 | see B2 |
| One fighter, defender's nose to it (field off / on) | 3.87 / 3.87 s to destroy | the same (`0114`) | none |
| One fighter, defender turning at full rate (off / on) | 3.87 / **7.62 s** (+97 %) | not stated | see N1 |
| Two fighters, front and back (off / on) | 2.05 / 2.58 s (+26 %) | not stated | – |
| Four fighters, one to each side (off / on) | 1.18 / 1.88 s (+59 %) | not stated | – |
| Zone 10 / 40 a second (off / on) | 29.5 / 55.0 s; 7.4 / 13.8 s (+86 %) | not stated | see N2 |
| Pulse impulse of a full defender | 85 × 15 = 1275 (builder's test, read) | as before parts | none |
| Time to refill an emptied defender shield | 340 / 15 = 22.7 s (computed: energy 30/s covers the 15/s draw) | about 23 s (`0114`) | none |

## Sector choice, per cause

How each was checked is in brackets.

- **Ships' and turrets' shots** (`Combat.java:499–502` → `hit` → `hurt`). The point told is the shot at contact. The centre used is the target's at the end of the step. A turret's shot takes the same path. [read, and measured in probe 1] Right for a target at rest. Wrong near the borders for a moving one: B2.
- **Beams** (`Combat.java:228`). The point is where the beam meets the target's circle, measured against the target's current position. [read] Right.
- **Shrapnel.** A shot, like any other: same as shots. [read]
- **Ship rams** (`ShipCollisions.java:115, 135`). The point is the contact point at contact time. The ships have then been moved on to the end of the step (`ShipCollisions.java:121`). [read, and measured in probe 1] B2.
- **Loose objects, mother-ship parts, mines and asteroids** (`LooseCollisions.java:323, 345`). The same construction as rams. A mother ship's part is a loose object (`FreeBodyState.Kind.PART`). [read; not measured] B2 applies in the same way.
- **Walls and bodies** (`World.java:872` → `Combat.impact` → `hurt`). The point told is the ship's *centre* at contact (`Mover.java:325` passes the mover's own x and y). Meanwhile `ships.x[i]` still holds the start of the step, because it is updated at `World.java:874`. So the direction is the ship's travel, not the wall. [read, and measured] B1.
- **Zones, star heat, blast waves** (`World.java:605, 622`, `Waves.java:201`). These are told at the centre and shared by quarters, as `0114` decides. [read; zone measured in probe 1, wave in probe 2] As designed. See N2 for what that design does.
- **Outright destruction** (deadly wall, star surface, one hit). These go through `destroy` → `emptyShield`. [read] Right.
- **Destruction through damage** (`hurt` → `wreck`). It does not empty the shield. [measured] B3.

## Findings

### H1 (Hinder): the class-balance test of W8 fails; scout v defender 16.3 %

- **What.** `ClassBalanceTest.eachPairOfShipClassesWinsBetweenAThirdAndTwoThirdsOfItsDuelsWithTheGamesNeutralPilot` fails at `9cb87953`:
  `Pairing[who=Dag, a=scout, b=defender, matches=40, winsA=5, winsB=32, draws=3] 0.163`.
  At `a724a463` it passes, with scout v defender at 40.0 %. Both runs are deterministic. The other pairs that include the defender also moved toward it: fighter v defender went from 48.8 % to 40.0 %.
- **Where.**
  - The test is `ai/src/test/java/net/force2dev/fysix2/ai/ClassBalanceTest.java:240` (`@Krav("FX_R03.04")`) and `:256` (the assertion). It is tagged `slow`, and `check` depends on `slowTest` (`build-logic/src/main/kotlin/fysix.java-base.gradle.kts:88`), so `quick` and the commit hook never see it.
  - The cause is `assets/data/ships/defender.json` (`directionalShield: true` with `shield: 85`), together with `DuelBot.java:222`.
- **The cause, isolated.**
  - With the bot's `fullShield` line reverted, scout v defender is 25.0 % and bomber v defender is 72.5 %. Both are out of band, so the shield itself breaks the band, and the bot change moves it as well.
  - Splitting the shield (21.25 a part, the customer's question 1) makes the defender far too weak: 85.0 %, 83.8 % and 91.3 % for scout, fighter and bomber against it.
- **Why it matters.**
  - FX_R03.04 is `klar`. This test is the W8 plan's proof of the 35–65 % band (`0080`, `0093`), and `check` now fails.
  - The ADR lists "whether the defender is now too strong" as not checked. It was checkable, and the answer is yes against the scout.
- **Fix.** The builder chooses; the customer can overrule. Tune the defender (the per-part shield, `shieldRate`, or the hull) until the neutral run is back in band, and run `:ai:slowTest` before the commit. Or, if the customer accepts a defender outside the band, the customer must say so, and `0093`'s band must be changed by the customer, not by the builder. Either way, record the new figures in `0114`.

### B1 (Brist): walls and bodies hit the part facing the direction of travel, and a ship touching the wall at the start of a step gets shared damage

- **What.** `Mover.contact` reports the ship's centre at contact as the point (`Mover.java:325`). `Combat.hurt` measures it from `ships.x/y`, which still holds the start of the step (`World.java:872` comes before `:874`). The vector is therefore the ship's displacement, so `sectorFacing` picks the part facing the velocity.
  - If the contact comes at the very start of the step, the displacement is zero. Then `x == ships.x[i] && y == ships.y[i]` holds (`Combat.java:698`), and the wall's damage is shared over all four parts, as if it came from no side.
- **Where.** Measured, with the same result at 300, 450 and 1000 e/s:
  - At a head-on approach, all 36 headings are right.
  - At 20°, 40°, 60° and 70° from the wall's normal, 22 %, 44 %, 67 % and 78 % of hits go to the wrong part. For example, a defender flying nose first at 60° into a wall on its right takes the hit on its front.
  - A defender already touching the wall and pushed into it at 400 e/s lost 40 on every part instead of 160 on the part facing the wall.
  - In the 40 bot matches, 2 of the 7 wall hits that reached a shield were shared this way, so it is not only a lab case.
- **Why it matters.**
  - FX_R06.11 is that a hit is taken on its side. `0114` says "where a ship struck a wall" decides the part.
  - A glancing hit on a cave wall is the common kind. In most of them the wrong part is emptied, and one side's hit spread over all four parts costs a quarter of it.
  - The equality test at `Combat.java:698` makes "no side" depend on the coincidence that two points are equal. That is fragile for any future cause as well.
- **Fix.**
  - Tell the impact at the point of contact, the centre minus the contact normal times the radius (`Mover` already keeps `touchNormalX/Y`), or measure it from the centre at contact.
  - Mark "no side" explicitly, for example with a flag or by cause (`ZONE`, `STAR`, `WAVE`), instead of comparing coordinates.
  - Add a `sim` test: a glancing wall hit on the right side empties the right part while the ship flies nose first.

### B2 (Brist): shots, rams and objects are judged from the centre at the end of the step

- **What.**
  - **Shots:** the point told is where the shot met the target, at the fraction `first` of the step (`Combat.java:499`). But `sectorFacing` measures it from the target's position at the end of the step.
  - **Rams and objects:** the contact point `cx, cy` is taken at the contact time (`ShipCollisions.java:115`, `LooseCollisions.java:323`), after which both ships are moved on (`ShipCollisions.java:121`).
  - The gap is up to one step of travel: 3.75 e at the soft cap, against a radius of 9.5.
- **Where.** Measured on a defender:
  - Cannon hits: wrong part 1.7 % at 200 e/s, 8.7 % at 450 e/s, 10.8 % at 900 e/s and 30.2 % at 1500 e/s. The largest angle error is 19.5° at 450.
  - Rams: 6.2 % at 450 e/s and 13.1 % at 900 e/s.
  - At rest, no error.
- **Why it matters.** The error is systematic. The point is measured from where the ship has gone, so hits are pushed toward the side facing away from its travel: a defender flying forward takes border hits on its sides and back that belong to its front and sides. The builder's tests use stationary targets only, so they cannot see this.
- **Fix.** Pass the centre at contact to `hurt`, or tell the point relative to it. `moveShots` has `startX/startY` and `first`, and `collide` has `ax, ay`. Add a `sim` test with a target crossing at speed, with a hit just inside a part's border.

### B3 (Brist): destruction by damage leaves the other parts' shield on a destroyed ship

- **What.** `Combat.hurt` calls `wreck` when the hull runs out (`Combat.java:720–722`). `wreck` (`Combat.java:822–838`) does not empty the shield; only `destroy` does (`:759`).
  - Before this part that did not matter: the hull could only run out after the whole shield had.
  - Now a defender can lose its hull through one knocked-out part while the other three hold.
- **Where.**
  - Measured: a defender lasered on the front until destroyed reads `destroyed=true shield=255.0 sectors=[0.0, 85.0, 85.0, 85.0]`. Five seconds later, with no lives left, the status is unchanged.
  - In the 40 bot matches, 16,340 defender steps were destroyed with shield above zero.
  - `0114`, "Emptied and filled whole": "Destruction empties every part".
- **Why it matters.**
  - `WorldView.status` reports shield on a ship that is out of the match.
  - The state sum carries it, which is deterministic but meaningless.
  - The ADR's statement is false for the most common kind of destruction.
  - Nothing draws a destroyed ship, so the player does not see it today. But any reader of `status.shield()`, such as a bot, a team summary or a later HUD, would.
- **Fix.** `ships.emptyShield(i)` in `wreck`, or at `Combat.java:721`. Add an assertion to `aPartKnockedOutLetsItsSidesHitsThrough…` or a sibling test: hit through the knocked-out part until destroyed, and check that every part reads 0.

### N1 (Anmärkning): turning doubles the defender's life against one attacker

- **What.** `0114` says "A ship attacked from one side meets the shield of a whole ship of its class, as before". That is true only while it keeps the same side to the attacker.
- **Measured.** One fighter with a cannon at 200 e:
  - with its nose to the fighter, the defender lasts 3.87 s, field on or off;
  - turning at full rate, it lasts 7.62 s with the field and 3.87 s without, which is +97 %.
  - Against two fighters front and back, +26 %; against four, +59 %.
- **Why it matters.** Turning a fresh side to the fire is a real skill, but it costs the defender its aim, since the laser fires along the nose. Whether that trade is fun, and whether a human defender becomes much harder to kill than the bot's (which does not turn its sides, `0114`), is for the human check. The ADR should state the figure.

### N2 (Anmärkning): damage from no side meets four times the shield

- **What.** Shared by quarters, a zone, a star's heat or a blast wave meets all 340 of the defender's shield before the hull, where it used to meet 85.
- **Measured.** In a zone of 10 a second the defender lasts 55.0 s instead of 29.5 s (+86 %). At 40 a second it lasts 13.8 s instead of 7.4 s.
  - A bomb's wave (at most 2500 × 0.012 = 30 at the centre) costs each part 7.5.
  - A part already knocked out sends its quarter into the hull, while the other three still hold.
- **Why it matters.** `0114` lists "whether a quarter-shared zone or star is fair to it" as a question. Here are the figures for it. A blast wave has a clear direction, its centre, so calling it "from no side" is a choice worth putting to the customer.

### N3 (Anmärkning): the pulse now costs four times as much shield

- **What.** The pulse empties all four parts (`Abilities.java:244`) but pushes as hard as one (`:231`). Its cost is therefore 340 shield and about 23 s of recharge for the same impulse that used to cost 85 and about 6 s.
- **Why it matters.** It makes the pulse much less attractive on the defender, the class that carries it. `0114` explains the impulse but not the cost. For the human check.

### N4 (Anmärkning): the duel bot's dodge threshold is the sum

- **What.** `DuelBot.java:862` and `:1024` compare the sum with `dodgeBelow × 340`, which is 170.
- **Why it matters.** A defender with its front knocked out holds 255, so it will not dodge, even though its open side faces the enemy. `0114` says the bot does not yet use sides. With the line reverted the balance moved a great deal (H1), so this choice is part of the balance, not a detail.

## What holds

- **The sum.** The shield is the sum of its parts in every path that writes it: hurt (directional and shared), recharge (weakest first, `Combat.java:844–888`), `fillShield` (setup, respawn and `refill`), `emptyShield` (pulse and `destroy`).
  - No other code writes a player's ship's shield. Pads, pickups and `equip` do not touch it; `equip` is followed by `Respawns.place` → `refill`.
  - Measured drift: at most 1.1e-13. `fillWeakestFirst` terminates, since each pass fills one part or spends the rest.
- **Determinism.** The lab runs twice with 0 differing checkpoints, and its sum is unchanged because the lab flies no defender. `Ships.hash` mixes the parts in only for a class with the field (`Ships.java:601`). Bot matches with a defender replay to the same sum.
- **Recharge.** It restarts after `shieldDelay` from the last hit on any part, puts 15 a second into the weakest part first, and takes energy as before. The builder's test of this passes, and I read the code.
- **One hit** (`0113`) still destroys through `destroy`, which empties every part.
- **`ShipDef.withWeapons`** carries the new field (`ShipDef.java:413`), so part B's N5 risk did not happen here.

## Not checked

- Mother-ship parts and turrets against a defender were not measured. I read that they use the paths of objects and shots (B2).
- Waves, team modes and a recording played back with a defender.
- How the arcs read in play, and whether turning a fresh side feels right. That is the human check.
- The all-personalities balance report (`ClassBalanceTest`'s other test) was not run.
