# W6 Bots and Waves: scope

**Goal** (`docs/genomforandeplan.md`, W6): opponents that are worth playing against, and that a level builder can direct. Written in English at the customer's request.

## What was built

| Part | Module | Commits | Decision |
|---|---|---|---|
| Level format 6 with stars, cannon turrets, pickups, explosive containers and mines; tuning format 6 | `format` | 4539191 | `docs/adr/0062` |
| A star pulls as a planet, destroys on touch and burns near; turrets aim, lead their shot and fire; containers and mines blow up and set each other off; pickups give fuel, energy, rounds, or a while of changed mass or size | `sim` | f267f00, c279db9, a5b1387, 6bae581, 8a65806 | `0062` |
| The objects drawn by shape; a lab scene that measures them | `client-core`, `lab` | d64c410, 9e9fad6, ab51509 | `0062` |
| The duel bot: a priority order (avoid a crash, avoid shots, refuel or repair, its task or an attack, else patrol), three difficulties from `assets/data/bots.json`, the predicted path for not falling into bodies | `ai`, `format` | 4e3f5b1, 9a9d795 | `0063` |
| Computer ships placed in a level with a behaviour (follow a path, guard a zone, escort, hunt, flee); four enemy types (drone, fighter, bomber, minelayer); mines laid by ships; the mode Waves; the level Vågbrytaren | `format`, `sim`, `ai`, `client-core` | 3c6d363, 4ec9061, e9e233c, 54c0a99 | `0065` |
| The editor's tools for paths, groups and waves, and a ship's behaviour chosen with what it names | `editor-core`, `client-core`, `client-gdx` | 12ebba9, 49a0c52 | `0066` |
| A wave's coming in shown and heard | `client-core` | b9906c8 | `0066` |
| Tests the gate's reviews asked for: the priority order at every level, and for a ship on a path, a guard and an escort (not yet for a ship that flees), the chosen difficulty reaching the enemies, a wave's line lasting its time, Vågbrytaren's starts, a shared team's colour, two probe images | `ai`, `client-core`, `client-gdx` | b94901d, 4e58784, a346f8d, bc7bcb3, d59a30c, d319fc6, c060901, 4a98d5e | – |
| What the gate's reviews found, fixed: a ship coming in pushes into room, never into a wall; a player stranded dry in the Waves comes back, a bot lands on a pad on a planet, and a ship above a landed target comes within reach, so every Waves match ends; the minelayer lays behind its motion; a turret leads for drag; the check sees the frame and the pads; nulls and unreadable files are refused, naming them, and never stop the game or the check | `format`, `sim`, `ai`, `client-core` | cf24d12, b435315, 7977413, 925825e, 3f5bde0, 08c478a, 23268eb, e4588b3, 2260ac6, c0e47ea, 4fd88e3, 6b61634, 2eee2f9, 56cf26c, 6b05ade, 4493923, 530f342, 9dea5f3, ba49d6c, 75f8ec1, 58f88d1, 183e4f0 | `0065`, `0069` |

## Reviews during the wave

Each part had an architecture and a requirements review of its own (`arkitektur-botar.md`, `krav-botar.md`, `arkitektur-fiender.md`, `krav-fiender.md`, `arkitektur-verktyg.md`, `krav-verktyg.md`); their findings were fixed in the commits marked "fix" above, or are listed as open in the gate report. The gate's own reviews, in up to three rounds, are listed in `grindrapport.md`.

## What is larger than the wave

| Requirement | Built in W6 | What remains | Comes |
|---|---|---|---|
| FX_R06.10 | Turrets aim with limited turn rate and field of view, and lead their shot | Turrets on mother ships (W8). And `0062` promised turret difficulty "with the bots' difficulties of W6": not built, so turrets always leave gravity out, as the lowest level should | W8; the difficulty is an open point |
| FX_R07.03.11 | Pickups of fuel, energy, rounds, mass and size | What the text's "vapen" means: rounds of a weapon the ship carries, as built, or a new weapon | The customer's answer |
| FX_R11.22 | Groups composed in the editor, sent in by waves | Groups sent in by an event, as the text says | W7 (missions' events, `0067`) |

## What a test cannot tell

Whether the bots feel fair, whether the easy one can be beaten and the hard one cannot (the plan's human check); whether Waves is fun and grows harder as it should for a person; how the enemies read in flight and at play zoom; the wave's sound. These are for the playtest.
